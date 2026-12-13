package vn.edu.ute.nckh.dotdangky;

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
import vn.edu.ute.nckh.dotdangky.entity.CapDeTai;
import vn.edu.ute.nckh.dotdangky.entity.DotDangKy;
import vn.edu.ute.nckh.security.SecurityUser;
import vn.edu.ute.nckh.user.NguoiDungRepository;
import vn.edu.ute.nckh.user.entity.NguoiDung;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DotDangKyService {

    private final DotDangKyRepository repository;
    private final NguoiDungRepository nguoiDungRepository;

    public record DotDto(Long idDot, String tenDot, String namHoc, CapDeTai capDeTai,
                         LocalDate ngayBatDau, LocalDate ngayKetThuc, Boolean trangThaiMo,
                         BigDecimal quyKinhPhi, Integer soNgayHanKyHopDong, String moTa) {}
    public record DotRequest(String tenDot, String namHoc, CapDeTai capDeTai,
                             LocalDate ngayBatDau, LocalDate ngayKetThuc,
                             BigDecimal quyKinhPhi, Integer soNgayHanKyHopDong, String moTa) {}

    @Transactional(readOnly = true)
    public Page<DotDto> list(CapDeTai cap, String namHoc, Boolean dangMo, Pageable pageable) {
        Specification<DotDangKy> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (cap != null) predicates.add(cb.equal(root.get("capDeTai"), cap));
            if (namHoc != null && !namHoc.isBlank()) predicates.add(cb.equal(root.get("namHoc"), namHoc));
            if (dangMo != null) predicates.add(cb.equal(root.get("trangThaiMo"), dangMo));
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        return repository.findAll(spec, pageable).map(DotDangKyService::toDto);
    }

    @Transactional
    @Audited(action = "CREATE_DOT_DANG_KY", entity = "dot_dang_ky")
    public DotDto create(DotRequest req, SecurityUser actor) {
        validate(req);
        NguoiDung creator = nguoiDungRepository.findById(actor.getId())
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy người dùng", HttpStatus.NOT_FOUND));
        DotDangKy dot = new DotDangKy();
        apply(dot, req);
        dot.setTrangThaiMo(Boolean.TRUE);
        dot.setTaoBoi(creator);
        return toDto(repository.save(dot));
    }

    @Transactional
    @Audited(action = "UPDATE_DOT_DANG_KY", entity = "dot_dang_ky")
    public DotDto update(Long id, DotRequest req) {
        DotDangKy dot = find(id);
        validate(req);
        apply(dot, req);
        return toDto(repository.save(dot));
    }

    @Transactional
    @Audited(action = "CLOSE_DOT_DANG_KY", entity = "dot_dang_ky")
    public DotDto close(Long id) {
        DotDangKy dot = find(id);
        dot.setTrangThaiMo(Boolean.FALSE);
        return toDto(repository.save(dot));
    }

    @Transactional
    @Audited(action = "OPEN_DOT_DANG_KY", entity = "dot_dang_ky")
    public DotDto open(Long id) {
        DotDangKy dot = find(id);
        LocalDate now = LocalDate.now();
        if (now.isBefore(dot.getNgayBatDau()) || now.isAfter(dot.getNgayKetThuc())) {
            throw new BusinessException("GUARD_FAILED_409", "Chỉ mở đợt trong khoảng thời gian đăng ký", HttpStatus.CONFLICT);
        }
        dot.setTrangThaiMo(Boolean.TRUE);
        return toDto(repository.save(dot));
    }

    private DotDangKy find(Long id) {
        return repository.findById(id).orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy đợt đăng ký", HttpStatus.NOT_FOUND));
    }

    private void validate(DotRequest req) {
        if (req.tenDot() == null || req.tenDot().isBlank() || req.namHoc() == null || req.namHoc().isBlank()
                || req.capDeTai() == null || req.ngayBatDau() == null || req.ngayKetThuc() == null) {
            throw new BusinessException("VALIDATION_422", "Thiếu tên đợt, năm học, cấp đề tài hoặc thời gian đăng ký", HttpStatus.UNPROCESSABLE_ENTITY);
        }
        if (req.ngayKetThuc().isBefore(req.ngayBatDau())) {
            throw new BusinessException("VALIDATION_422", "Ngày kết thúc phải từ ngày bắt đầu trở đi", HttpStatus.UNPROCESSABLE_ENTITY);
        }
        if (req.soNgayHanKyHopDong() != null && req.soNgayHanKyHopDong() < 1) {
            throw new BusinessException("VALIDATION_422", "Số ngày hạn ký hợp đồng phải lớn hơn 0", HttpStatus.UNPROCESSABLE_ENTITY);
        }
    }

    private void apply(DotDangKy dot, DotRequest req) {
        dot.setTenDot(req.tenDot().trim());
        dot.setNamHoc(req.namHoc().trim());
        dot.setCapDeTai(req.capDeTai());
        dot.setNgayBatDau(req.ngayBatDau());
        dot.setNgayKetThuc(req.ngayKetThuc());
        dot.setQuyKinhPhi(req.quyKinhPhi());
        dot.setSoNgayHanKyHopDong(req.soNgayHanKyHopDong());
        dot.setMoTa(req.moTa());
    }

    private static DotDto toDto(DotDangKy dot) {
        return new DotDto(dot.getIdDot(), dot.getTenDot(), dot.getNamHoc(), dot.getCapDeTai(),
                dot.getNgayBatDau(), dot.getNgayKetThuc(), dot.getTrangThaiMo(), dot.getQuyKinhPhi(),
                dot.getSoNgayHanKyHopDong(), dot.getMoTa());
    }
}
