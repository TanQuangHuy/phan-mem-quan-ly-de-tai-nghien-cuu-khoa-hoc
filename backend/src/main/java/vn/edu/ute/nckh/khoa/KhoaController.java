package vn.edu.ute.nckh.khoa;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.ute.nckh.common.audit.Audited;
import vn.edu.ute.nckh.common.exception.BusinessException;
import vn.edu.ute.nckh.khoa.entity.Khoa;
import vn.edu.ute.nckh.khoa.entity.LoaiKhoa;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/khoa")
@RequiredArgsConstructor
public class KhoaController {

    private final KhoaRepository khoaRepository;

    public record KhoaDto(String maKhoa, String tenKhoa, LoaiKhoa loaiKhoa, LocalDateTime ngayTao) {
        public static KhoaDto from(Khoa k) {
            return new KhoaDto(k.getMaKhoa(), k.getTenKhoa(), k.getLoaiKhoa(), k.getNgayTao());
        }
    }

    public record CreateKhoaRequest(
            @NotBlank String maKhoa,
            @NotBlank String tenKhoa,
            @NotNull LoaiKhoa loaiKhoa
    ) {
    }

    public record UpdateKhoaRequest(
            String tenKhoa,
            LoaiKhoa loaiKhoa
    ) {
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<KhoaDto> list() {
        return khoaRepository.findAll().stream().map(KhoaDto::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Audited(action = "CREATE_KHOA", entity = "khoa")
    public KhoaDto create(@Valid @RequestBody CreateKhoaRequest req) {
        if (khoaRepository.existsById(req.maKhoa())) {
            throw new BusinessException("DUPLICATE_409", "Mã khoa/phòng đã tồn tại: " + req.maKhoa(), HttpStatus.CONFLICT);
        }
        Khoa k = new Khoa();
        k.setMaKhoa(req.maKhoa().trim().toUpperCase());
        k.setTenKhoa(req.tenKhoa().trim());
        k.setLoaiKhoa(req.loaiKhoa());
        return KhoaDto.from(khoaRepository.save(k));
    }

    @PatchMapping("/{ma}")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Audited(action = "UPDATE_KHOA", entity = "khoa")
    public KhoaDto update(@PathVariable String ma, @Valid @RequestBody UpdateKhoaRequest req) {
        Khoa k = khoaRepository.findById(ma)
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy khoa/phòng: " + ma, HttpStatus.NOT_FOUND));
        if (req.tenKhoa() != null && !req.tenKhoa().isBlank()) {
            k.setTenKhoa(req.tenKhoa().trim());
        }
        if (req.loaiKhoa() != null) {
            k.setLoaiKhoa(req.loaiKhoa());
        }
        return KhoaDto.from(khoaRepository.save(k));
    }
}
