package vn.edu.ute.nckh.detai.workflow;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import vn.edu.ute.nckh.baocao.BaoCaoTienDoRepository;
import vn.edu.ute.nckh.common.exception.BusinessException;
import vn.edu.ute.nckh.config.CauHinhService;
import vn.edu.ute.nckh.detai.BienBanBanGiaoRepository;
import vn.edu.ute.nckh.detai.DeTaiSanPhamRepository;
import vn.edu.ute.nckh.detai.DonViPhoiHopRepository;
import vn.edu.ute.nckh.detai.entity.DeTai;
import vn.edu.ute.nckh.detai.entity.NhomSanPham;
import vn.edu.ute.nckh.detai.entity.TrangThaiDeTai;
import vn.edu.ute.nckh.hoidong.HoiDongDeTaiRepository;
import vn.edu.ute.nckh.hoidong.entity.HoiDongDeTai;
import vn.edu.ute.nckh.hoidong.entity.KetQuaHoiDong;
import vn.edu.ute.nckh.hoidong.entity.LoaiHoiDong;
import vn.edu.ute.nckh.hoidong.entity.TrangThaiHoiDong;
import vn.edu.ute.nckh.hopdong.HopDongRepository;
import vn.edu.ute.nckh.hopdong.entity.HopDong;
import vn.edu.ute.nckh.quyetdinh.QuyetDinhDeTaiRepository;
import vn.edu.ute.nckh.quyetdinh.entity.LoaiQuyetDinh;
import vn.edu.ute.nckh.tailieu.TaiLieuDuAnRepository;
import vn.edu.ute.nckh.tailieu.entity.TrangThaiTaiLieu;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Guard (điều kiện tiên quyết) cho từng action theo WORKFLOW.md §3. */
@Component
@RequiredArgsConstructor
public class WorkflowGuards {

    private final TaiLieuDuAnRepository taiLieuRepo;
    private final DeTaiSanPhamRepository sanPhamRepo;
    private final DonViPhoiHopRepository donViPhoiHopRepo;
    private final HoiDongDeTaiRepository hoiDongDeTaiRepo;
    private final QuyetDinhDeTaiRepository quyetDinhDeTaiRepo;
    private final HopDongRepository hopDongRepo;
    private final BaoCaoTienDoRepository baoCaoRepo;
    private final BienBanBanGiaoRepository banGiaoRepo;
    private final CauHinhService cauHinh;

    public List<String> check(DeTai d, String action, Map<String, Object> payload) {
        List<String> errs = new ArrayList<>();
        switch (action) {
            case "submit" -> {
                var dot = d.getDotDangKy();
                LocalDate today = LocalDate.now();
                if (dot == null || !Boolean.TRUE.equals(dot.getTrangThaiMo())
                        || today.isBefore(dot.getNgayBatDau()) || today.isAfter(dot.getNgayKetThuc())) {
                    errs.add("Đợt đăng ký không mở hoặc đã hết hạn");
                }
                requireText(errs, d.getTieuDe(), "Tên đề tài");
                requireText(errs, d.getLinhVuc(), "Lĩnh vực");
                requireText(errs, d.getTinhCapThiet(), "Tính cấp thiết");
                requireText(errs, d.getMucTieu(), "Mục tiêu");
                requireText(errs, d.getNoiDungChinh(), "Nội dung chính");
                requireText(errs, d.getKetQuaDuKien(), "Sản phẩm & kết quả dự kiến");
                requireText(errs, d.getHieuQuaDuKien(), "Hiệu quả dự kiến");
                if (d.getTongKhoan() == null || d.getTongKhoan().signum() <= 0) errs.add("Nhu cầu kinh phí phải > 0");
                if (d.getThoiGianThucHien() == null || d.getThoiGianThucHien() <= 0) errs.add("Thời gian thực hiện phải > 0");
                boolean hasApplied = sanPhamRepo.findByDeTai_IdDeTaiOrderByIdAsc(d.getIdDeTai()).stream()
                        .anyMatch(sp -> sp.getNhom() == NhomSanPham.UNG_DUNG);
                if (hasApplied) {
                    boolean hasBm02 = hasDoc(d, "BM02") || donViPhoiHopRepo.findByDeTai_IdDeTaiOrderByIdAsc(d.getIdDeTai())
                            .stream().anyMatch(dv -> dv.getTaiLieuBm02() != null);
                    if (!hasBm02) errs.add("Có sản phẩm ứng dụng nên bắt buộc đính kèm BM.02");
                }
            }
            case "return", "list_fail", "select_fail", "change_rejected", "cancel_rejected", "request_cancel" -> {
                Object reason = payload.get("ly_do");
                if (reason == null || reason.toString().isBlank()) errs.add("Bắt buộc nhập lý do");
            }
            case "screen_ok" -> {
                // ASSUMPTION: "đã qua BCN Khoa" = đề tài đang PROPOSED (đã vào BM.03 của khoa).
            }
            case "list_pass" -> requireCouncilResult(errs, d, LoaiHoiDong.DANH_MUC, true, "BM.05");
            case "submit_proposal" -> {
                if (!hasDoc(d, "BM24")) errs.add("Chưa upload thuyết minh BM.24");
            }
            case "select_pass" -> {
                requireCouncilResult(errs, d, LoaiHoiDong.TUYEN_CHON, true, "BM.07");
                if (!quyetDinhDeTaiRepo.existsByDeTai_IdDeTaiAndQuyetDinh_LoaiQuyetDinh(d.getIdDeTai(), LoaiQuyetDinh.GIAO_NHIEM_VU)) {
                    errs.add("Chưa có Quyết định giao nhiệm vụ BM.21");
                }
            }
            case "sign_contract" -> {
                HopDong hd = hopDongRepo.findByDeTai_IdDeTai(d.getIdDeTai()).orElse(null);
                if (hd == null) {
                    errs.add("Chưa lập hợp đồng BM.22");
                } else {
                    if (hd.getNgayKy() == null) errs.add("Hợp đồng chưa có ngày ký");
                    if (hd.getHanKy() != null && hd.getNgayKy() != null && hd.getNgayKy().isAfter(hd.getHanKy())) {
                        errs.add("Ngày ký vượt quá hạn ký hợp đồng");
                    }
                    if (!hasDoc(d, "BM22")) errs.add("Chưa upload bản scan hợp đồng BM.22");
                }
            }
            case "contract_timeout" -> {
                HopDong hd = hopDongRepo.findByDeTai_IdDeTai(d.getIdDeTai()).orElse(null);
                if (hd == null) {
                    errs.add("Chưa lập hợp đồng BM.22 nên chưa thể xác định hạn ký");
                } else if (hd.getHanKy() == null) {
                    errs.add("Hợp đồng BM.22 chưa có hạn ký");
                } else if (!LocalDate.now().isAfter(hd.getHanKy())) {
                    errs.add("Chưa quá hạn ký hợp đồng");
                }
            }
            case "request_acceptance" -> {
                if (!hasDoc(d, "BM11")) errs.add("Thiếu đề nghị nghiệm thu BM.11");
                if (!hasDoc(d, "BM25")) errs.add("Thiếu báo cáo tổng kết BM.25");
            }
            case "acceptance_done" -> {
                var list = hoiDongDeTaiRepo.findByDeTai_IdDeTaiAndHoiDong_LoaiHoiDong(d.getIdDeTai(), LoaiHoiDong.NGHIEM_THU);
                boolean ok = list.stream().anyMatch(h -> Boolean.TRUE.equals(h.getDaChot())
                        && h.getHoiDong().getQuyetDinh() != null);
                if (!ok) errs.add("Chưa có QĐ BM.13 và biên bản BM.16 đã chốt");
            }
            case "result_pass", "result_fail" -> {
                if (d.getDiemTbNghiemThu() == null) {
                    errs.add("Chưa có điểm nghiệm thu");
                } else {
                    boolean pass = d.getDiemTbNghiemThu().compareTo(java.math.BigDecimal.valueOf(50)) >= 0;
                    if (action.equals("result_pass") && !pass) errs.add("Xếp loại Không đạt (<50)");
                    if (action.equals("result_fail") && pass) errs.add("Xếp loại đạt (≥50), không thể thanh lý");
                }
            }
            case "cancel_approved" -> {
                var list = hoiDongDeTaiRepo.findByDeTai_IdDeTaiAndHoiDong_LoaiHoiDong(d.getIdDeTai(), LoaiHoiDong.THANH_LY);
                if (list.stream().noneMatch(h -> Boolean.TRUE.equals(h.getDaChot()))) errs.add("Chưa có biên bản thanh lý BM.19 đã chốt");
            }
            case "handover_done" -> {
                if (!hasDoc(d, "BM23")) errs.add("Thiếu báo cáo giải trình BM.23");
                if (!banGiaoRepo.existsByDeTai_IdDeTai(d.getIdDeTai())) errs.add("Thiếu biên bản bàn giao BM.12");
                if (d.getSoXacNhanHoanThanh() == null) errs.add("Chưa cấp số xác nhận hoàn thành BM.20");
            }
            default -> {
            }
        }
        return errs;
    }

    private void requireCouncilResult(List<String> errs, DeTai d, LoaiHoiDong loai, boolean expectPass, String form) {
        HoiDongDeTai h = hoiDongDeTaiRepo
                .findFirstByDeTai_IdDeTaiAndHoiDong_LoaiHoiDongAndDaChotTrueOrderByNgayChotDesc(d.getIdDeTai(), loai)
                .orElse(null);
        if (h == null) {
            errs.add("Chưa có biên bản " + form + " đã chốt");
            return;
        }
        boolean pass = h.getKetQua() == KetQuaHoiDong.DAT;
        if (pass != expectPass) errs.add("Biên bản " + form + " không kết luận Đạt");
    }

    private boolean hasDoc(DeTai d, String ma) {
        return taiLieuRepo.existsByDeTai_IdDeTaiAndBieuMauDanhMuc_MaBieuMauAndTrangThaiNot(d.getIdDeTai(), ma, TrangThaiTaiLieu.SUPERSEDED);
    }

    private static void requireText(List<String> errs, String v, String label) {
        if (v == null || v.isBlank()) errs.add("Thiếu " + label);
    }

    public static void throwIfAny(List<String> errs) {
        if (!errs.isEmpty()) {
            throw new BusinessException("GUARD_FAILED_409", "Chưa đủ điều kiện chuyển trạng thái", HttpStatus.CONFLICT, errs);
        }
    }

    @SuppressWarnings("unused")
    private static boolean unused(TrangThaiDeTai t, TrangThaiHoiDong h) {
        return false;
    }
}
