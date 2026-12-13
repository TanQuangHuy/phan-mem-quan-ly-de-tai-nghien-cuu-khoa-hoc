package vn.edu.ute.nckh.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.ute.nckh.common.audit.Audited;
import vn.edu.ute.nckh.config.entity.CauHinhHeThong;
import vn.edu.ute.nckh.tailieu.BieuMauDanhMucRepository;
import vn.edu.ute.nckh.user.VaiTroRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class DanhMucCauHinhController {

    private final CauHinhHeThongRepository cauHinhRepository;
    private final BieuMauDanhMucRepository bieuMauRepository;
    private final VaiTroRepository vaiTroRepository;

    public record CauHinhItemDto(@NotBlank String khoaCauHinh, @NotBlank String giaTri, String moTa) {
    }

    @GetMapping("/api/v1/cau-hinh")
    @PreAuthorize("hasAnyRole('ADMIN','QLKH')")
    @Transactional(readOnly = true)
    public List<CauHinhHeThong> listCauHinh() {
        return cauHinhRepository.findAll();
    }

    @PutMapping("/api/v1/cau-hinh")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    @Audited(action = "UPDATE_CAU_HINH", entity = "cau_hinh_he_thong")
    public List<CauHinhHeThong> updateCauHinh(@Valid @RequestBody List<CauHinhItemDto> items) {
        for (CauHinhItemDto item : items) {
            CauHinhHeThong entity = cauHinhRepository.findById(item.khoaCauHinh()).orElseGet(() -> {
                CauHinhHeThong c = new CauHinhHeThong();
                c.setKhoaCauHinh(item.khoaCauHinh());
                return c;
            });
            entity.setGiaTri(item.giaTri());
            if (item.moTa() != null) {
                entity.setMoTa(item.moTa());
            }
            cauHinhRepository.save(entity);
        }
        return cauHinhRepository.findAll();
    }

    @GetMapping("/api/v1/danh-muc/linh-vuc")
    public List<String> linhVuc() {
        return List.of(
                "Khoa học Tự nhiên",
                "Khoa học Kỹ thuật và Công nghệ",
                "Khoa học Môi trường",
                "Kinh tế – Xã hội – Nhân văn",
                "Khoa học Nông – Lâm – Ngư nghiệp",
                "An toàn lao động",
                "Khoa học Giáo dục",
                "Khoa học Y – Dược",
                "Sở hữu trí tuệ"
        );
    }

    @GetMapping("/api/v1/danh-muc/loai-hinh")
    public List<Map<String, String>> loaiHinh() {
        return List.of(
                Map.of("code", "CO_BAN", "label", "Nghiên cứu cơ bản"),
                Map.of("code", "UNG_DUNG", "label", "Nghiên cứu ứng dụng"),
                Map.of("code", "TRIEN_KHAI", "label", "Triển khai thực nghiệm")
        );
    }

    @GetMapping("/api/v1/danh-muc/muc-chi")
    public List<Map<String, Object>> mucChi() {
        return List.of(
                Map.of("mucChi", 1, "tenMucChi", "Chi công lao động trực tiếp"),
                Map.of("mucChi", 2, "tenMucChi", "Chi mua vật tư, nguyên, nhiên, vật liệu"),
                Map.of("mucChi", 3, "tenMucChi", "Chi sửa chữa, mua sắm tài sản cố định"),
                Map.of("mucChi", 4, "tenMucChi", "Chi hội thảo khoa học, công tác phí"),
                Map.of("mucChi", 5, "tenMucChi", "Chi trả dịch vụ thuê ngoài"),
                Map.of("mucChi", 6, "tenMucChi", "Chi điều tra, khảo sát thu thập số liệu"),
                Map.of("mucChi", 7, "tenMucChi", "Chi văn phòng phẩm, thông tin liên lạc, in ấn"),
                Map.of("mucChi", 8, "tenMucChi", "Chi Hội đồng tự đánh giá kết quả đề tài"),
                Map.of("mucChi", 9, "tenMucChi", "Chi quản lý chung đề tài"),
                Map.of("mucChi", 10, "tenMucChi", "Chi khác liên quan trực tiếp đến đề tài")
        );
    }

    @GetMapping("/api/v1/danh-muc/bieu-mau")
    @Transactional(readOnly = true)
    public Object bieuMau() {
        return bieuMauRepository.findAll();
    }

    @GetMapping("/api/v1/danh-muc/vai-tro")
    @Transactional(readOnly = true)
    public Object vaiTro() {
        return vaiTroRepository.findAll();
    }
}
