package vn.edu.ute.nckh.tailieu;

import lombok.RequiredArgsConstructor;
import org.apache.tika.Tika;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;
import vn.edu.ute.nckh.common.audit.AuditService;
import vn.edu.ute.nckh.common.audit.Audited;
import vn.edu.ute.nckh.common.exception.BusinessException;
import vn.edu.ute.nckh.common.scope.ScopeService;
import vn.edu.ute.nckh.detai.DeTaiRepository;
import vn.edu.ute.nckh.detai.entity.DeTai;
import vn.edu.ute.nckh.security.SecurityUser;
import vn.edu.ute.nckh.tailieu.entity.BieuMauDanhMuc;
import vn.edu.ute.nckh.tailieu.entity.TaiLieuDuAn;
import vn.edu.ute.nckh.tailieu.entity.TrangThaiTaiLieu;
import vn.edu.ute.nckh.user.NguoiDungRepository;
import vn.edu.ute.nckh.user.entity.NguoiDung;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaiLieuService {

    private static final long MAX_BYTES = 20L * 1024 * 1024;
    private static final Map<String, List<String>> MIME_BY_EXTENSION = Map.ofEntries(
            Map.entry("pdf", List.of("application/pdf")),
            Map.entry("docx", List.of("application/vnd.openxmlformats-officedocument.wordprocessingml.document", "application/zip", "application/x-tika-ooxml")),
            Map.entry("xlsx", List.of("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "application/zip", "application/x-tika-ooxml")),
            Map.entry("zip", List.of("application/zip", "application/x-zip-compressed")),
            Map.entry("jpg", List.of("image/jpeg")),
            Map.entry("jpeg", List.of("image/jpeg")),
            Map.entry("png", List.of("image/png")),
            Map.entry("gif", List.of("image/gif")),
            Map.entry("webp", List.of("image/webp")),
            Map.entry("bmp", List.of("image/bmp", "image/x-ms-bmp")),
            Map.entry("tif", List.of("image/tiff")),
            Map.entry("tiff", List.of("image/tiff"))
    );

    private final TaiLieuDuAnRepository taiLieuRepository;
    private final BieuMauDanhMucRepository bieuMauRepository;
    private final DeTaiRepository deTaiRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final ScopeService scopeService;
    private final AuditService auditService;

    @Value("${app.storage.root-dir:../storage}")
    private String storageRoot;

    public record TaiLieuDto(Long idTaiLieu, String maBieuMau, String tenBieuMau, String tenTapTin,
                             Long kichThuoc, String loaiTapTin, Integer phienBan,
                             TrangThaiTaiLieu trangThai, Long idPhienBanTruoc, java.time.LocalDateTime ngayTao) {}

    @Transactional(readOnly = true)
    public List<TaiLieuDto> list(Long idDeTai, String maBieuMau, SecurityUser actor) {
        DeTai deTai = findScopedProject(idDeTai, actor);
        List<TaiLieuDuAn> files = maBieuMau == null || maBieuMau.isBlank()
                ? taiLieuRepository.findByDeTai_IdDeTaiOrderByNgayTaoDesc(idDeTai)
                : taiLieuRepository.findByDeTai_IdDeTaiAndBieuMauDanhMuc_MaBieuMauOrderByPhienBanDesc(idDeTai, maBieuMau);
        return files.stream().map(TaiLieuService::toDto).toList();
    }

    @Transactional
    @Audited(action = "UPLOAD_DOCUMENT", entity = "tai_lieu_du_an")
    public TaiLieuDto upload(Long idDeTai, String maBieuMau, MultipartFile file, SecurityUser actor) {
        DeTai deTai = deTaiRepository.findByIdForUpdate(idDeTai)
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy đề tài", HttpStatus.NOT_FOUND));
        scopeService.assertCanViewDeTai(deTai, actor);
        if (!scopeService.canViewDeTai(deTai, actor) || !(actor.hasAnyRole("ADMIN", "QLKH", "BCN_KHOA")
                || actor.getId().equals(deTai.getChuNhiem().getIdNguoiDung()))) {
            throw new BusinessException("SCOPE_403", "Bạn không có quyền tải tài liệu lên đề tài này", HttpStatus.FORBIDDEN);
        }
        if (deTai.getDaDongHoSo()) throw new BusinessException("LOCKED_409", "Hồ sơ đã đóng, không thể tải tài liệu mới", HttpStatus.CONFLICT);
        if (file == null || file.isEmpty()) throw new BusinessException("VALIDATION_422", "Tệp tải lên đang trống", HttpStatus.UNPROCESSABLE_ENTITY);
        if (file.getSize() > MAX_BYTES) throw new BusinessException("FILE_TOO_LARGE_413", "Tệp vượt quá giới hạn 20 MB", HttpStatus.PAYLOAD_TOO_LARGE);
        BieuMauDanhMuc form = bieuMauRepository.findById(maBieuMau)
                .orElseThrow(() -> new BusinessException("VALIDATION_422", "Mã biểu mẫu không hợp lệ", HttpStatus.UNPROCESSABLE_ENTITY));
        String originalName = StringUtils.cleanPath(file.getOriginalFilename() == null ? "tai-lieu" : file.getOriginalFilename());
        String extension = extensionOf(originalName);
        List<String> allowedMimes = MIME_BY_EXTENSION.get(extension);
        if (allowedMimes == null) throw new BusinessException("VALIDATION_422", "Định dạng tệp không được hỗ trợ", HttpStatus.UNPROCESSABLE_ENTITY);
        byte[] bytes;
        String detected;
        try {
            bytes = file.getBytes();
            detected = new Tika().detect(new ByteArrayInputStream(bytes), originalName).toLowerCase(Locale.ROOT);
        } catch (IOException ex) {
            throw new BusinessException("VALIDATION_422", "Không thể đọc tệp tải lên", HttpStatus.UNPROCESSABLE_ENTITY);
        }
        if (!allowedMimes.contains(detected)) throw new BusinessException("VALIDATION_422", "Nội dung tệp không khớp với định dạng " + extension, HttpStatus.UNPROCESSABLE_ENTITY);

        TaiLieuDuAn previous = taiLieuRepository.findFirstByDeTai_IdDeTaiAndBieuMauDanhMuc_MaBieuMauOrderByPhienBanDesc(idDeTai, maBieuMau).orElse(null);
        int version = previous == null ? 1 : previous.getPhienBan() + 1;
        Path root = Path.of(storageRoot).toAbsolutePath().normalize();
        Path relative = Path.of("de-tai", String.valueOf(idDeTai), UUID.randomUUID() + "." + extension);
        Path target = root.resolve(relative).normalize();
        if (!target.startsWith(root)) throw new BusinessException("VALIDATION_422", "Đường dẫn lưu tệp không hợp lệ", HttpStatus.UNPROCESSABLE_ENTITY);
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, bytes, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (IOException ex) {
            throw new BusinessException("FILE_STORAGE_500", "Không thể lưu tệp lên máy chủ", HttpStatus.INTERNAL_SERVER_ERROR);
        }

        try {
            NguoiDung uploader = nguoiDungRepository.findById(actor.getId())
                    .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy tài khoản tải lên", HttpStatus.NOT_FOUND));
            if (previous != null) previous.setTrangThai(TrangThaiTaiLieu.SUPERSEDED);
            TaiLieuDuAn document = new TaiLieuDuAn();
            document.setDeTai(deTai); document.setBieuMauDanhMuc(form); document.setTenTapTin(originalName);
            document.setDuongDanTapTin(root.relativize(target).toString()); document.setKichThuoc((long) bytes.length);
            document.setLoaiTapTin(detected); document.setTaiLenBoi(uploader); document.setPhienBan(version);
            document.setTrangThai(TrangThaiTaiLieu.SUBMITTED); document.setPhienBanTruoc(previous);
            return toDto(taiLieuRepository.saveAndFlush(document));
        } catch (RuntimeException ex) {
            try { Files.deleteIfExists(target); } catch (IOException ignored) { }
            throw ex;
        }
    }

    @Transactional
    public ResponseEntity<InputStreamResource> download(Long id, SecurityUser actor) {
        TaiLieuDuAn document = taiLieuRepository.findById(id)
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy tài liệu", HttpStatus.NOT_FOUND));
        scopeService.assertCanViewDeTai(document.getDeTai(), actor);
        Path root = Path.of(storageRoot).toAbsolutePath().normalize();
        if (document.getDuongDanTapTin() == null) throw new BusinessException("NOT_FOUND_404", "Tài liệu chưa có tệp lưu trữ", HttpStatus.NOT_FOUND);
        Path file = root.resolve(document.getDuongDanTapTin()).normalize();
        if (!file.startsWith(root) || !Files.isRegularFile(file)) {
            throw new BusinessException("NOT_FOUND_404", "Không tìm thấy tệp trên hệ thống lưu trữ", HttpStatus.NOT_FOUND);
        }
        try {
            auditService.log("DOWNLOAD_DOCUMENT", "tai_lieu_du_an", String.valueOf(id), Map.of("id_de_tai", document.getDeTai().getIdDeTai()));
            String dispositionName = UriUtils.encode(document.getTenTapTin(), java.nio.charset.StandardCharsets.UTF_8);
            return ResponseEntity.ok().contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .contentLength(document.getKichThuoc())
                    .header("Content-Disposition", "attachment; filename*=UTF-8''" + dispositionName)
                    .body(new InputStreamResource(Files.newInputStream(file)));
        } catch (IOException ex) {
            throw new BusinessException("FILE_STORAGE_500", "Không thể đọc tệp", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    private DeTai findScopedProject(Long id, SecurityUser actor) {
        DeTai deTai = deTaiRepository.findWithDetailsByIdDeTai(id)
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy đề tài", HttpStatus.NOT_FOUND));
        scopeService.assertCanViewDeTai(deTai, actor);
        return deTai;
    }

    private static String extensionOf(String name) {
        int dot = name.lastIndexOf('.');
        if (dot < 0 || dot == name.length() - 1) return "";
        return name.substring(dot + 1).toLowerCase(Locale.ROOT);
    }

    private static TaiLieuDto toDto(TaiLieuDuAn document) {
        return new TaiLieuDto(document.getIdTaiLieu(), document.getBieuMauDanhMuc().getMaBieuMau(),
                document.getBieuMauDanhMuc().getTenBieuMau(), document.getTenTapTin(), document.getKichThuoc(),
                document.getLoaiTapTin(), document.getPhienBan(), document.getTrangThai(),
                document.getPhienBanTruoc() == null ? null : document.getPhienBanTruoc().getIdTaiLieu(), document.getNgayTao());
    }
}
