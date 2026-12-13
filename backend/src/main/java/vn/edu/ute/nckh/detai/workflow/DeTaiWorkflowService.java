package vn.edu.ute.nckh.detai.workflow;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ute.nckh.common.audit.AuditService;
import vn.edu.ute.nckh.common.exception.BusinessException;
import vn.edu.ute.nckh.detai.DeTaiRepository;
import vn.edu.ute.nckh.detai.ThanhVienDeTaiRepository;
import vn.edu.ute.nckh.detai.entity.DeTai;
import vn.edu.ute.nckh.detai.entity.TrangThaiDeTai;
import vn.edu.ute.nckh.security.SecurityUser;
import vn.edu.ute.nckh.thongbao.ThongBaoService;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Nơi DUY NHẤT được thay đổi de_tai.trang_thai (CLAUDE.md §2).
 */
@Service
@RequiredArgsConstructor
public class DeTaiWorkflowService {

    private final DeTaiRepository deTaiRepository;
    private final ThanhVienDeTaiRepository thanhVienDeTaiRepository;
    private final WorkflowGuards guards;
    private final AuditService auditService;
    private final ThongBaoService thongBaoService;

    /** actor == null nghĩa là job hệ thống. */
    @Transactional
    public DeTai transition(Long idDeTai, String action, SecurityUser actor, Map<String, Object> payload) {
        Map<String, Object> p = payload == null ? Map.of() : payload;
        DeTai d = deTaiRepository.findByIdForUpdate(idDeTai)
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy đề tài", HttpStatus.NOT_FOUND));

        TrangThaiDeTai from = d.getTrangThai();
        TransitionTable.TransitionRule rule = TransitionTable.from(from).get(action);
        if (rule == null) {
            throw new BusinessException("INVALID_STATE_409",
                    "Không thể thực hiện '" + action + "' khi đề tài ở trạng thái " + from, HttpStatus.CONFLICT);
        }
        if (!isAllowed(d, rule, actor)) {
            throw new BusinessException("FORBIDDEN_403", "Bạn không có quyền thực hiện thao tác này", HttpStatus.FORBIDDEN);
        }
        WorkflowGuards.throwIfAny(guards.check(d, action, p));

        applySideEffects(d, action, p);
        d.transitionTo(rule.to());
        deTaiRepository.save(d);

        // CONTRACT_SIGNED -> IN_PROGRESS tự động (WORKFLOW §3: start do hệ thống)
        if (rule.to() == TrangThaiDeTai.CONTRACT_SIGNED) {
            d.transitionTo(TrangThaiDeTai.IN_PROGRESS);
            logTransition(d, "start", TrangThaiDeTai.CONTRACT_SIGNED, TrangThaiDeTai.IN_PROGRESS, Map.of("auto", true), null);
        }

        logTransition(d, action, from, rule.to(), p, actor);
        notifyParties(d, action, p);
        return d;
    }

    private void applySideEffects(DeTai d, String action, Map<String, Object> p) {
        Object lyDo = p.get("ly_do");
        switch (action) {
            case "submit" -> d.setNgayNop(LocalDateTime.now());
            case "return" -> d.setLyDoTraLai(String.valueOf(lyDo));
            case "list_fail", "select_fail" -> d.setLyDoLoai(String.valueOf(lyDo));
            case "contract_timeout" -> d.setLyDoLoai("Quá hạn ký hợp đồng");
            case "list_pass" -> {
                if (d.getThuyetMinh() == null || d.getThuyetMinh().isEmpty()) {
                    Map<String, Object> bm24 = new LinkedHashMap<>();
                    bm24.put("tieuDe", d.getTieuDe());
                    bm24.put("linhVuc", d.getLinhVuc());
                    bm24.put("loaiNghienCuu", d.getLoaiNghienCuu() == null ? null : d.getLoaiNghienCuu().name());
                    bm24.put("thoiGianThucHien", d.getThoiGianThucHien());
                    bm24.put("tinhCapThiet", d.getTinhCapThiet());
                    bm24.put("mucTieu", d.getMucTieu());
                    bm24.put("noiDungChinh", d.getNoiDungChinh());
                    bm24.put("ketQuaDuKien", d.getKetQuaDuKien());
                    bm24.put("hieuQuaDuKien", d.getHieuQuaDuKien());
                    d.setThuyetMinh(bm24);
                }
            }
            default -> {
            }
        }
    }

    public boolean isAllowed(DeTai d, TransitionTable.TransitionRule rule, SecurityUser actor) {
        if (actor == null) {
            return rule.roles().contains("SYSTEM");
        }
        for (String role : rule.roles()) {
            if (role.equals("OWNER")) {
                if (d.getChuNhiem() != null && actor.getId().equals(d.getChuNhiem().getIdNguoiDung())) return true;
            } else if (role.equals("BCN_KHOA")) {
                if (actor.hasRole("BCN_KHOA") && d.getKhoa() != null && d.getKhoa().getMaKhoa().equals(actor.getMaKhoa())) return true;
            } else if (!role.equals("SYSTEM") && actor.hasRole(role)) {
                return true;
            }
        }
        return false;
    }

    public List<String> availableActions(DeTai d, SecurityUser actor) {
        List<String> res = new ArrayList<>();
        TransitionTable.from(d.getTrangThai()).forEach((action, rule) -> {
            if (actor != null && isAllowed(d, rule, actor) && !rule.roles().equals(Set.of("SYSTEM"))) {
                res.add(action);
            }
        });
        return res;
    }

    private void logTransition(DeTai d, String action, TrangThaiDeTai from, TrangThaiDeTai to, Map<String, Object> p, SecurityUser actor) {
        Map<String, Object> detail = new LinkedHashMap<>();
        detail.put("from", from.name());
        detail.put("to", to.name());
        detail.put("payload", p);
        if (actor == null) {
            auditService.log("TRANSITION:" + action, "de_tai", String.valueOf(d.getIdDeTai()), detail);
        } else {
            auditService.log("TRANSITION:" + action, "de_tai", String.valueOf(d.getIdDeTai()), detail);
        }
    }

    private void notifyParties(DeTai d, String action, Map<String, Object> p) {
        String ma = d.getMaDeTai();
        String khoa = d.getKhoa() != null ? d.getKhoa().getMaKhoa() : null;
        var cn = d.getChuNhiem();
        switch (action) {
            case "submit" -> thongBaoService.notifyRoles(List.of("BCN_KHOA"), khoa, d, "NOP_DE_XUAT",
                    "Đề xuất mới " + ma, "Đề tài \"" + d.getTieuDe() + "\" vừa được nộp.");
            case "return" -> thongBaoService.notifyUser(cn, d, "TRA_LAI", "Đề tài " + ma + " bị trả lại",
                    "Lý do: " + p.get("ly_do"));
            case "list_pass", "list_fail", "select_pass", "select_fail", "result_pass", "result_fail" -> {
                thongBaoService.notifyUser(cn, d, "KET_QUA", "Kết quả xét duyệt đề tài " + ma, "Hành động: " + action);
                thongBaoService.notifyRoles(List.of("BCN_KHOA"), khoa, d, "KET_QUA", "Kết quả đề tài " + ma, "Hành động: " + action);
                if (action.equals("select_pass")) {
                    thongBaoService.notifyRoles(List.of("KH_TC"), null, d, "GIAO_NHIEM_VU", "QĐ giao nhiệm vụ đề tài " + ma, null);
                }
            }
            case "change_approved", "change_rejected" -> {
                thongBaoService.notifyUser(cn, d, "DIEU_CHINH", "Yêu cầu điều chỉnh đề tài " + ma, "Kết quả: " + action);
                thongBaoService.notifyRoles(List.of("BCN_KHOA"), khoa, d, "DIEU_CHINH", "Yêu cầu điều chỉnh đề tài " + ma, "Kết quả: " + action);
            }
            default -> thongBaoService.notifyUser(cn, d, "CHUYEN_TRANG_THAI",
                    "Đề tài " + ma + " chuyển trạng thái", "Hành động: " + action);
        }
    }

    @SuppressWarnings("unused")
    private ThanhVienDeTaiRepository members() {
        return thanhVienDeTaiRepository;
    }
}
