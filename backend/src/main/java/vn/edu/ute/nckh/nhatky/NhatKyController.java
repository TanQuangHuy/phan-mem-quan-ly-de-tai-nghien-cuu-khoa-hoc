package vn.edu.ute.nckh.nhatky;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.ute.nckh.common.dto.PageResponse;
import vn.edu.ute.nckh.nhatky.entity.NhatKyHeThong;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/nhat-ky")
@RequiredArgsConstructor
public class NhatKyController {

    private final NhatKyHeThongRepository nhatKyRepository;

    public record NhatKyDto(
            Long idNhatKy,
            Long idNguoiDung,
            String tenDangNhap,
            String hoTen,
            String hanhDong,
            String tenThucThe,
            String idThucThe,
            String diaChiIp,
            Map<String, Object> chiTiet,
            LocalDateTime ngayTao
    ) {
        public static NhatKyDto from(NhatKyHeThong nk) {
            return new NhatKyDto(
                    nk.getIdNhatKy(),
                    nk.getNguoiDung() != null ? nk.getNguoiDung().getIdNguoiDung() : null,
                    nk.getNguoiDung() != null ? nk.getNguoiDung().getTenDangNhap() : null,
                    nk.getNguoiDung() != null ? nk.getNguoiDung().getHoTen() : "HỆ THỐNG",
                    nk.getHanhDong(),
                    nk.getTenThucThe(),
                    nk.getIdThucThe(),
                    nk.getDiaChiIp(),
                    nk.getChiTiet(),
                    nk.getNgayTao()
            );
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(readOnly = true)
    public PageResponse<NhatKyDto> list(
            @RequestParam(name = "id_nguoi_dung", required = false) Long idNguoiDung,
            @RequestParam(name = "ten_thuc_the", required = false) String tenThucThe,
            @RequestParam(name = "id_thuc_the", required = false) String idThucThe,
            @RequestParam(name = "hanh_dong", required = false) String hanhDong,
            @RequestParam(name = "tu", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tu,
            @RequestParam(name = "den", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate den,
            @PageableDefault(size = 20, sort = "ngayTao", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        Specification<NhatKyHeThong> spec = (root, query, cb) -> {
            List<Predicate> preds = new ArrayList<>();
            if (idNguoiDung != null) {
                preds.add(cb.equal(root.get("nguoiDung").get("idNguoiDung"), idNguoiDung));
            }
            if (tenThucThe != null && !tenThucThe.isBlank()) {
                preds.add(cb.equal(root.get("tenThucThe"), tenThucThe));
            }
            if (idThucThe != null && !idThucThe.isBlank()) {
                preds.add(cb.equal(root.get("idThucThe"), idThucThe));
            }
            if (hanhDong != null && !hanhDong.isBlank()) {
                preds.add(cb.like(cb.lower(root.get("hanhDong")), "%" + hanhDong.toLowerCase() + "%"));
            }
            if (tu != null) {
                preds.add(cb.greaterThanOrEqualTo(root.get("ngayTao"), tu.atStartOfDay()));
            }
            if (den != null) {
                preds.add(cb.lessThan(root.get("ngayTao"), den.plusDays(1).atStartOfDay()));
            }
            return cb.and(preds.toArray(new Predicate[0]));
        };
        Page<NhatKyDto> page = nhatKyRepository.findAll(spec, pageable).map(NhatKyDto::from);
        return PageResponse.from(page);
    }
}
