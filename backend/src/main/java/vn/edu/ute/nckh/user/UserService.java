package vn.edu.ute.nckh.user;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.ute.nckh.common.audit.Audited;
import vn.edu.ute.nckh.common.dto.PageResponse;
import vn.edu.ute.nckh.common.exception.BusinessException;
import vn.edu.ute.nckh.khoa.KhoaRepository;
import vn.edu.ute.nckh.user.entity.LoaiNguoiDung;
import vn.edu.ute.nckh.user.entity.NguoiDung;
import vn.edu.ute.nckh.user.entity.NguoiDungVaiTro;
import vn.edu.ute.nckh.user.entity.TrangThaiNguoiDung;
import vn.edu.ute.nckh.user.entity.VaiTro;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final NguoiDungRepository nguoiDungRepository;
    private final NguoiDungVaiTroRepository nguoiDungVaiTroRepository;
    private final VaiTroRepository vaiTroRepository;
    private final KhoaRepository khoaRepository;
    private final PasswordEncoder passwordEncoder;

    public record UserDto(
            Long idNguoiDung,
            String tenDangNhap,
            String hoTen,
            String email,
            String soDienThoai,
            LoaiNguoiDung loaiNguoiDung,
            String maKhoa,
            String tenKhoa,
            String chucVuHoc,
            String hocVi,
            String chucDanhKhoaHoc,
            Short namSinh,
            String donViCongTac,
            String chuyenMon,
            String diaChiLienHe,
            Boolean laNguoiNgoaiTruong,
            TrangThaiNguoiDung trangThai,
            Set<String> roles,
            LocalDateTime ngayTao
    ) {
    }

    public record CreateUserRequest(
            String tenDangNhap,
            String matKhau,
            String hoTen,
            String email,
            String soDienThoai,
            LoaiNguoiDung loaiNguoiDung,
            String maKhoa,
            String chucVuHoc,
            String hocVi,
            String chucDanhKhoaHoc,
            Short namSinh,
            String donViCongTac,
            String chuyenMon,
            String diaChiLienHe,
            Boolean laNguoiNgoaiTruong,
            List<String> roles
    ) {
    }

    public record UpdateUserRequest(
            String hoTen,
            String email,
            String soDienThoai,
            LoaiNguoiDung loaiNguoiDung,
            String maKhoa,
            String chucVuHoc,
            String hocVi,
            String chucDanhKhoaHoc,
            Short namSinh,
            String donViCongTac,
            String chuyenMon,
            String diaChiLienHe,
            Boolean laNguoiNgoaiTruong,
            TrangThaiNguoiDung trangThai,
            String matKhauMoi
    ) {
    }

    public record UpdateProfileRequest(
            String hoTen,
            String email,
            String soDienThoai,
            String hocVi,
            String chucDanhKhoaHoc,
            Short namSinh,
            String donViCongTac,
            String chuyenMon,
            String diaChiLienHe
    ) {
    }

    @Transactional(readOnly = true)
    public UserDto toDto(NguoiDung u) {
        Set<String> roles = new LinkedHashSet<>();
        nguoiDungVaiTroRepository.findByNguoiDung_IdNguoiDung(u.getIdNguoiDung())
                .forEach(r -> roles.add(r.getVaiTro().getMaVaiTro()));
        if (roles.isEmpty() && u.getLoaiNguoiDung() != null) {
            roles.add(u.getLoaiNguoiDung().name());
        }
        return new UserDto(
                u.getIdNguoiDung(),
                u.getTenDangNhap(),
                u.getHoTen(),
                u.getEmail(),
                u.getSoDienThoai(),
                u.getLoaiNguoiDung(),
                u.getKhoa() != null ? u.getKhoa().getMaKhoa() : null,
                u.getKhoa() != null ? u.getKhoa().getTenKhoa() : null,
                u.getChucVuHoc(),
                u.getHocVi(),
                u.getChucDanhKhoaHoc(),
                u.getNamSinh(),
                u.getDonViCongTac(),
                u.getChuyenMon(),
                u.getDiaChiLienHe(),
                u.getLaNguoiNgoaiTruong(),
                u.getTrangThai(),
                roles,
                u.getNgayTao()
        );
    }

    @Transactional(readOnly = true)
    public UserDto getById(Long id) {
        NguoiDung u = nguoiDungRepository.findById(id)
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy người dùng", HttpStatus.NOT_FOUND));
        return toDto(u);
    }

    @Transactional(readOnly = true)
    public PageResponse<UserDto> listUsers(String q, String maKhoa, String vaiTro, TrangThaiNguoiDung trangThai, Pageable pageable) {
        Specification<NguoiDung> spec = (root, query, cb) -> {
            List<Predicate> preds = new ArrayList<>();
            if (q != null && !q.isBlank()) {
                String kw = "%" + q.trim().toLowerCase() + "%";
                preds.add(cb.or(
                        cb.like(cb.lower(root.get("tenDangNhap")), kw),
                        cb.like(cb.lower(root.get("hoTen")), kw),
                        cb.like(cb.lower(root.get("email")), kw)
                ));
            }
            if (maKhoa != null && !maKhoa.isBlank()) {
                preds.add(cb.equal(root.get("khoa").get("maKhoa"), maKhoa));
            }
            if (trangThai != null) {
                preds.add(cb.equal(root.get("trangThai"), trangThai));
            }
            if (vaiTro != null && !vaiTro.isBlank()) {
                var sub = query.subquery(Long.class);
                var r = sub.from(NguoiDungVaiTro.class);
                sub.select(r.get("nguoiDung").get("idNguoiDung"))
                        .where(cb.equal(r.get("vaiTro").get("maVaiTro"), vaiTro));
                preds.add(root.get("idNguoiDung").in(sub));
            }
            return cb.and(preds.toArray(new Predicate[0]));
        };
        Page<UserDto> page = nguoiDungRepository.findAll(spec, pageable).map(this::toDto);
        return PageResponse.from(page);
    }

    @Transactional
    @Audited(action = "CREATE_USER", entity = "nguoi_dung")
    public UserDto createUser(CreateUserRequest req) {
        if (req.tenDangNhap() == null || req.tenDangNhap().isBlank()
                || req.matKhau() == null || req.matKhau().isBlank()
                || req.hoTen() == null || req.hoTen().isBlank()
                || req.email() == null || req.email().isBlank()
                || req.loaiNguoiDung() == null) {
            throw new BusinessException("VALIDATION_422", "Thiếu thông tin bắt buộc khi tạo người dùng", HttpStatus.UNPROCESSABLE_ENTITY);
        }
        if (nguoiDungRepository.existsByTenDangNhap(req.tenDangNhap().trim())) {
            throw new BusinessException("DUPLICATE_409", "Tên đăng nhập đã tồn tại", HttpStatus.CONFLICT);
        }
        if (nguoiDungRepository.existsByEmail(req.email().trim())) {
            throw new BusinessException("DUPLICATE_409", "Email đã tồn tại", HttpStatus.CONFLICT);
        }

        NguoiDung u = new NguoiDung();
        u.setTenDangNhap(req.tenDangNhap().trim());
        u.setMatKhauHash(passwordEncoder.encode(req.matKhau()));
        u.setHoTen(req.hoTen().trim());
        u.setEmail(req.email().trim());
        u.setSoDienThoai(req.soDienThoai());
        u.setLoaiNguoiDung(req.loaiNguoiDung());
        if (req.maKhoa() != null && !req.maKhoa().isBlank()) {
            u.setKhoa(khoaRepository.findById(req.maKhoa())
                    .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy khoa: " + req.maKhoa(), HttpStatus.NOT_FOUND)));
        }
        u.setChucVuHoc(req.chucVuHoc());
        u.setHocVi(req.hocVi());
        u.setChucDanhKhoaHoc(req.chucDanhKhoaHoc());
        u.setNamSinh(req.namSinh());
        u.setDonViCongTac(req.donViCongTac());
        u.setChuyenMon(req.chuyenMon());
        u.setDiaChiLienHe(req.diaChiLienHe());
        u.setLaNguoiNgoaiTruong(Boolean.TRUE.equals(req.laNguoiNgoaiTruong()));
        u.setTrangThai(TrangThaiNguoiDung.ACTIVE);

        NguoiDung saved = nguoiDungRepository.save(u);
        Collection<String> roleCodes = (req.roles() == null || req.roles().isEmpty())
                ? List.of(req.loaiNguoiDung().name())
                : req.roles();
        assignRolesInternal(saved, roleCodes);
        return toDto(saved);
    }

    @Transactional
    @Audited(action = "UPDATE_USER", entity = "nguoi_dung")
    public UserDto updateUser(Long id, UpdateUserRequest req) {
        NguoiDung u = nguoiDungRepository.findById(id)
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy người dùng", HttpStatus.NOT_FOUND));
        if (req.hoTen() != null && !req.hoTen().isBlank()) {
            u.setHoTen(req.hoTen().trim());
        }
        if (req.email() != null && !req.email().isBlank() && !req.email().trim().equalsIgnoreCase(u.getEmail())) {
            if (nguoiDungRepository.existsByEmail(req.email().trim())) {
                throw new BusinessException("DUPLICATE_409", "Email đã được sử dụng", HttpStatus.CONFLICT);
            }
            u.setEmail(req.email().trim());
        }
        if (req.soDienThoai() != null) u.setSoDienThoai(req.soDienThoai());
        if (req.loaiNguoiDung() != null) u.setLoaiNguoiDung(req.loaiNguoiDung());
        if (req.maKhoa() != null) {
            if (req.maKhoa().isBlank()) {
                u.setKhoa(null);
            } else {
                u.setKhoa(khoaRepository.findById(req.maKhoa())
                        .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy khoa: " + req.maKhoa(), HttpStatus.NOT_FOUND)));
            }
        }
        if (req.chucVuHoc() != null) u.setChucVuHoc(req.chucVuHoc());
        if (req.hocVi() != null) u.setHocVi(req.hocVi());
        if (req.chucDanhKhoaHoc() != null) u.setChucDanhKhoaHoc(req.chucDanhKhoaHoc());
        if (req.namSinh() != null) u.setNamSinh(req.namSinh());
        if (req.donViCongTac() != null) u.setDonViCongTac(req.donViCongTac());
        if (req.chuyenMon() != null) u.setChuyenMon(req.chuyenMon());
        if (req.diaChiLienHe() != null) u.setDiaChiLienHe(req.diaChiLienHe());
        if (req.laNguoiNgoaiTruong() != null) u.setLaNguoiNgoaiTruong(req.laNguoiNgoaiTruong());
        if (req.trangThai() != null) u.setTrangThai(req.trangThai());
        if (req.matKhauMoi() != null && !req.matKhauMoi().isBlank()) {
            u.setMatKhauHash(passwordEncoder.encode(req.matKhauMoi()));
        }
        return toDto(nguoiDungRepository.save(u));
    }

    @Transactional
    @Audited(action = "UPDATE_PROFILE", entity = "nguoi_dung")
    public UserDto updateProfile(Long userId, UpdateProfileRequest req) {
        NguoiDung u = nguoiDungRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy người dùng", HttpStatus.NOT_FOUND));
        if (req.hoTen() != null && !req.hoTen().isBlank()) u.setHoTen(req.hoTen().trim());
        if (req.email() != null && !req.email().isBlank() && !req.email().trim().equalsIgnoreCase(u.getEmail())) {
            if (nguoiDungRepository.existsByEmail(req.email().trim())) {
                throw new BusinessException("DUPLICATE_409", "Email đã được sử dụng", HttpStatus.CONFLICT);
            }
            u.setEmail(req.email().trim());
        }
        if (req.soDienThoai() != null) u.setSoDienThoai(req.soDienThoai());
        if (req.hocVi() != null) u.setHocVi(req.hocVi());
        if (req.chucDanhKhoaHoc() != null) u.setChucDanhKhoaHoc(req.chucDanhKhoaHoc());
        if (req.namSinh() != null) u.setNamSinh(req.namSinh());
        if (req.donViCongTac() != null) u.setDonViCongTac(req.donViCongTac());
        if (req.chuyenMon() != null) u.setChuyenMon(req.chuyenMon());
        if (req.diaChiLienHe() != null) u.setDiaChiLienHe(req.diaChiLienHe());
        return toDto(nguoiDungRepository.save(u));
    }

    @Transactional
    @Audited(action = "UPDATE_USER_ROLES", entity = "nguoi_dung_vai_tro")
    public UserDto updateRoles(Long userId, Collection<String> roleCodes) {
        NguoiDung u = nguoiDungRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy người dùng", HttpStatus.NOT_FOUND));
        if (roleCodes == null || roleCodes.isEmpty()) {
            throw new BusinessException("VALIDATION_422", "Người dùng phải có ít nhất 1 vai trò", HttpStatus.UNPROCESSABLE_ENTITY);
        }
        nguoiDungVaiTroRepository.deleteByUserId(userId);
        nguoiDungVaiTroRepository.flush();
        assignRolesInternal(u, roleCodes);
        return toDto(u);
    }

    public void assignRolesInternal(NguoiDung user, Collection<String> roleCodes) {
        Set<String> uniqueCodes = new LinkedHashSet<>(roleCodes);
        for (String code : uniqueCodes) {
            VaiTro vt = vaiTroRepository.findById(code)
                    .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Vai trò không tồn tại: " + code, HttpStatus.NOT_FOUND));
            NguoiDungVaiTro ndvt = new NguoiDungVaiTro();
            ndvt.setNguoiDung(user);
            ndvt.setVaiTro(vt);
            nguoiDungVaiTroRepository.save(ndvt);
        }
    }

    @Transactional
    @Audited(action = "IMPORT_USERS", entity = "nguoi_dung")
    public Map<String, Object> importFromExcel(MultipartFile file, String defaultRawPassword) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("VALIDATION_422", "Vui lòng chọn tệp Excel (.xlsx)", HttpStatus.UNPROCESSABLE_ENTITY);
        }
        int created = 0;
        int skipped = 0;
        DataFormatter formatter = new DataFormatter();
        try (InputStream is = file.getInputStream(); Workbook wb = new XSSFWorkbook(is)) {
            Sheet sheet = wb.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                String username = formatter.formatCellValue(row.getCell(0)).trim();
                String hoTen = formatter.formatCellValue(row.getCell(1)).trim();
                String email = formatter.formatCellValue(row.getCell(2)).trim();
                String maKhoa = formatter.formatCellValue(row.getCell(3)).trim();
                String loaiStr = formatter.formatCellValue(row.getCell(4)).trim();
                String hocVi = formatter.formatCellValue(row.getCell(5)).trim();
                if (username.isEmpty() || email.isEmpty()) {
                    skipped++;
                    continue;
                }
                if (nguoiDungRepository.existsByTenDangNhap(username) || nguoiDungRepository.existsByEmail(email)) {
                    skipped++;
                    continue;
                }
                LoaiNguoiDung loai = loaiStr.isEmpty() ? LoaiNguoiDung.GIANG_VIEN : LoaiNguoiDung.valueOf(loaiStr);
                String rawPw = (defaultRawPassword != null && !defaultRawPassword.isBlank()) ? defaultRawPassword : username + "@Ute";
                createUser(new CreateUserRequest(
                        username, rawPw, hoTen.isEmpty() ? username : hoTen, email,
                        null, loai, maKhoa.isEmpty() ? null : maKhoa,
                        null, hocVi.isEmpty() ? null : hocVi, null, null, null, null, null, false, List.of(loai.name())
                ));
                created++;
            }
        } catch (BusinessException be) {
            throw be;
        } catch (Exception ex) {
            throw new BusinessException("VALIDATION_422", "Không đọc được tệp Excel import người dùng: " + ex.getMessage(), HttpStatus.UNPROCESSABLE_ENTITY);
        }
        return Map.of("created", created, "skipped", skipped);
    }
}
