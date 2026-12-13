package vn.edu.ute.nckh.detai;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ute.nckh.common.audit.Audited;
import vn.edu.ute.nckh.common.exception.BusinessException;
import vn.edu.ute.nckh.common.scope.ScopeService;
import vn.edu.ute.nckh.detai.entity.DeTai;
import vn.edu.ute.nckh.detai.entity.LoaiNghienCuu;
import vn.edu.ute.nckh.detai.entity.TrangThaiDeTai;
import vn.edu.ute.nckh.detai.workflow.DeTaiWorkflowService;
import vn.edu.ute.nckh.dotdangky.DotDangKyRepository;
import vn.edu.ute.nckh.dotdangky.entity.DotDangKy;
import vn.edu.ute.nckh.khoa.KhoaRepository;
import vn.edu.ute.nckh.khoa.entity.Khoa;
import vn.edu.ute.nckh.security.SecurityUser;
import vn.edu.ute.nckh.user.NguoiDungRepository;
import vn.edu.ute.nckh.user.entity.NguoiDung;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DeTaiService {

    private final DeTaiRepository deTaiRepository;
    private final DotDangKyRepository dotDangKyRepository;
    private final KhoaRepository khoaRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final ScopeService scopeService;
    private final DeTaiWorkflowService workflowService;

    public record DeTaiDto(Long idDeTai, String maDeTai, String tieuDe, String linhVuc,
                           LoaiNghienCuu loaiNghienCuu, Integer thoiGianThucHien,
                           BigDecimal tongKhoan, BigDecimal khoanDuocCap, Long idDot,
                           String maKhoa, String tenKhoa, Long idChuNhiem,
                           String tenChuNhiem, TrangThaiDeTai trangThai,
                           LocalDate ngayTao, LocalDate ngayNop, List<String> availableActions) {}

    public record ProposalRequest(Long idDot, String maKhoa, String tieuDe, String linhVuc,
                                  LoaiNghienCuu loaiNghienCuu, Integer thoiGianThucHien,
                                  BigDecimal tongKhoan, String tinhCapThiet, String mucTieu,
                                  String noiDungChinh, String ketQuaDuKien, String hieuQuaDuKien,
                                  Map<String, Object> bm01) {}

    @Transactional(readOnly = true)
    public Page<DeTaiDto> list(SecurityUser actor, Long idDot, String maKhoa,
                               TrangThaiDeTai trangThai, String query, Long idChuNhiem,
                               Pageable pageable) {
        Specification<DeTai> spec = scopeService.buildDeTaiScopeSpecification(actor)
                .and((root, q, cb) -> {
                    List<Predicate> predicates = new ArrayList<>();
                    if (idDot != null) predicates.add(cb.equal(root.get("dotDangKy").get("idDot"), idDot));
                    if (maKhoa != null && !maKhoa.isBlank()) predicates.add(cb.equal(root.get("khoa").get("maKhoa"), maKhoa));
                    if (trangThai != null) predicates.add(cb.equal(root.get("trangThai"), trangThai));
                    if (idChuNhiem != null) predicates.add(cb.equal(root.get("chuNhiem").get("idNguoiDung"), idChuNhiem));
                    if (query != null && !query.isBlank()) {
                        String keyword = "%" + query.trim().toLowerCase() + "%";
                        predicates.add(cb.or(cb.like(cb.lower(root.get("maDeTai")), keyword), cb.like(cb.lower(root.get("tieuDe")), keyword)));
                    }
                    return cb.and(predicates.toArray(Predicate[]::new));
                });
        return deTaiRepository.findAll(spec, pageable).map(deTai -> toDto(deTai, actor));
    }

    @Transactional(readOnly = true)
    public DeTaiDto get(Long id, SecurityUser actor) {
        DeTai deTai = deTaiRepository.findWithDetailsByIdDeTai(id)
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy đề tài", HttpStatus.NOT_FOUND));
        scopeService.assertCanViewDeTai(deTai, actor);
        return toDto(deTai, actor);
    }

    @Transactional
    @Audited(action = "CREATE_DE_TAI", entity = "de_tai")
    public DeTaiDto create(ProposalRequest req, SecurityUser actor) {
        if (req.idDot() == null || req.loaiNghienCuu() == null || req.thoiGianThucHien() == null) {
            throw new BusinessException("VALIDATION_422", "Thiếu đợt đăng ký, loại nghiên cứu hoặc thời gian thực hiện", HttpStatus.UNPROCESSABLE_ENTITY);
        }
        DotDangKy dot = dotDangKyRepository.findById(req.idDot())
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy đợt đăng ký", HttpStatus.NOT_FOUND));
        LocalDate today = LocalDate.now();
        if (!Boolean.TRUE.equals(dot.getTrangThaiMo()) || today.isBefore(dot.getNgayBatDau()) || today.isAfter(dot.getNgayKetThuc())) {
            throw new BusinessException("GUARD_FAILED_409", "Đợt đăng ký không mở hoặc đã hết hạn", HttpStatus.CONFLICT);
        }
        NguoiDung chuNhiem = nguoiDungRepository.findById(actor.getId())
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy người dùng", HttpStatus.NOT_FOUND));
        String maKhoa = req.maKhoa() == null || req.maKhoa().isBlank() ? actor.getMaKhoa() : req.maKhoa();
        if (actor.hasRole("BCN_KHOA") && !actor.hasAnyRole("ADMIN", "QLKH", "BGH")
                && (actor.getMaKhoa() == null || !actor.getMaKhoa().equals(maKhoa))) {
            throw new BusinessException("SCOPE_403", "Ban chủ nhiệm chỉ được tạo đề tài trong khoa của mình", HttpStatus.FORBIDDEN);
        }
        if (!actor.hasAnyRole("ADMIN", "QLKH", "BGH", "BCN_KHOA")
                && (maKhoa == null || !maKhoa.equals(actor.getMaKhoa()))) {
            throw new BusinessException("SCOPE_403", "Chỉ được tạo đề tài trong khoa của tài khoản", HttpStatus.FORBIDDEN);
        }
        // Serialize code allocation per department so concurrent requests cannot choose the same sequence.
        Khoa khoa = khoaRepository.findByMaKhoaForUpdate(maKhoa)
                .orElseThrow(() -> new BusinessException("VALIDATION_422", "Khoa không hợp lệ", HttpStatus.UNPROCESSABLE_ENTITY));
        DeTai deTai = new DeTai();
        deTai.setMaDeTai(generateCode(today.getYear(), maKhoa));
        deTai.setTieuDe(req.tieuDe() == null ? "" : req.tieuDe().trim());
        deTai.setLinhVuc(req.linhVuc() == null ? "" : req.linhVuc().trim());
        deTai.setLoaiNghienCuu(req.loaiNghienCuu());
        deTai.setThoiGianThucHien(req.thoiGianThucHien());
        deTai.setTongKhoan(req.tongKhoan() == null ? BigDecimal.ZERO : req.tongKhoan());
        deTai.setTinhCapThiet(req.tinhCapThiet());
        deTai.setMucTieu(req.mucTieu());
        deTai.setNoiDungChinh(req.noiDungChinh());
        deTai.setKetQuaDuKien(req.ketQuaDuKien());
        deTai.setHieuQuaDuKien(req.hieuQuaDuKien());
        Map<String, Object> bm01 = new LinkedHashMap<>(req.bm01() == null ? Map.of() : req.bm01());
        deTai.setThuyetMinh(bm01);
        deTai.setDotDangKy(dot);
        deTai.setKhoa(khoa);
        deTai.setChuNhiem(chuNhiem);
        return toDto(deTaiRepository.saveAndFlush(deTai), actor);
    }

    @Transactional
    public DeTaiDto transition(Long id, String action, Map<String, Object> payload, SecurityUser actor) {
        DeTai changed = workflowService.transition(id, action, actor, payload);
        return toDto(changed, actor);
    }

    @Transactional
    @Audited(action = "UPDATE_DE_TAI", entity = "de_tai")
    public DeTaiDto updateDraft(Long id, ProposalRequest req, SecurityUser actor) {
        DeTai deTai = deTaiRepository.findWithDetailsByIdDeTai(id)
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy đề tài", HttpStatus.NOT_FOUND));
        scopeService.assertIsChuNhiem(deTai, actor);
        if (deTai.getTrangThai() != TrangThaiDeTai.DRAFT) {
            throw new BusinessException("INVALID_STATE_409", "Chỉ được sửa BM.01 khi đề tài ở trạng thái DRAFT", HttpStatus.CONFLICT);
        }
        if (req.tieuDe() != null) deTai.setTieuDe(req.tieuDe().trim());
        if (req.linhVuc() != null) deTai.setLinhVuc(req.linhVuc().trim());
        if (req.loaiNghienCuu() != null) deTai.setLoaiNghienCuu(req.loaiNghienCuu());
        if (req.thoiGianThucHien() != null) deTai.setThoiGianThucHien(req.thoiGianThucHien());
        if (req.tongKhoan() != null) deTai.setTongKhoan(req.tongKhoan());
        if (req.tinhCapThiet() != null) deTai.setTinhCapThiet(req.tinhCapThiet());
        if (req.mucTieu() != null) deTai.setMucTieu(req.mucTieu());
        if (req.noiDungChinh() != null) deTai.setNoiDungChinh(req.noiDungChinh());
        if (req.ketQuaDuKien() != null) deTai.setKetQuaDuKien(req.ketQuaDuKien());
        if (req.hieuQuaDuKien() != null) deTai.setHieuQuaDuKien(req.hieuQuaDuKien());
        if (req.bm01() != null) deTai.setThuyetMinh(new LinkedHashMap<>(req.bm01()));
        return toDto(deTaiRepository.save(deTai), actor);
    }

    private String generateCode(int year, String maKhoa) {
        String prefix = "T" + year + "-" + maKhoa + "-";
        for (int attempt = 0; attempt < 3; attempt++) {
            List<String> codes = deTaiRepository.findCodesByPrefixOrderByDesc(prefix);
            int next = codes.isEmpty() ? 1 : Integer.parseInt(codes.getFirst().substring(prefix.length())) + 1;
            String code = prefix + "%03d".formatted(next);
            if (!deTaiRepository.existsByMaDeTai(code)) return code;
        }
        throw new BusinessException("DUPLICATE_409", "Không cấp được mã đề tài, vui lòng thử lại", HttpStatus.CONFLICT);
    }

    private DeTaiDto toDto(DeTai deTai, SecurityUser actor) {
        return new DeTaiDto(deTai.getIdDeTai(), deTai.getMaDeTai(), deTai.getTieuDe(), deTai.getLinhVuc(),
                deTai.getLoaiNghienCuu(), deTai.getThoiGianThucHien(), deTai.getTongKhoan(), deTai.getKhoanDuocCap(),
                deTai.getDotDangKy() == null ? null : deTai.getDotDangKy().getIdDot(),
                deTai.getKhoa() == null ? null : deTai.getKhoa().getMaKhoa(),
                deTai.getKhoa() == null ? null : deTai.getKhoa().getTenKhoa(),
                deTai.getChuNhiem() == null ? null : deTai.getChuNhiem().getIdNguoiDung(),
                deTai.getChuNhiem() == null ? null : deTai.getChuNhiem().getHoTen(), deTai.getTrangThai(),
                deTai.getNgayTao() == null ? null : deTai.getNgayTao().toLocalDate(),
                deTai.getNgayNop() == null ? null : deTai.getNgayNop().toLocalDate(),
                workflowService.availableActions(deTai, actor));
    }
}
