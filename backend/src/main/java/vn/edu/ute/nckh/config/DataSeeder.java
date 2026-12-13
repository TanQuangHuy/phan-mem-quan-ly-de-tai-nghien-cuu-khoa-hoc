package vn.edu.ute.nckh.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ute.nckh.dotdangky.DotDangKyRepository;
import vn.edu.ute.nckh.dotdangky.entity.CapDeTai;
import vn.edu.ute.nckh.dotdangky.entity.DotDangKy;
import vn.edu.ute.nckh.user.NguoiDungRepository;
import vn.edu.ute.nckh.user.UserService;
import vn.edu.ute.nckh.user.entity.LoaiNguoiDung;

import java.time.LocalDate;
import java.util.List;

@Component
@Profile("dev")
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final NguoiDungRepository nguoiDungRepository;
    private final UserService userService;
    private final DotDangKyRepository dotDangKyRepository;

    @Value("${SEED_DEFAULT_PASSWORD:}")
    private String seedPassword;

    private record Demo(String u, String name, LoaiNguoiDung type, String khoa, List<String> roles, boolean external) {}

    @Override
    @Transactional
    public void run(String... args) {
        if (seedPassword == null || seedPassword.isBlank()) {
            log.warn("SEED_DEFAULT_PASSWORD chưa đặt – bỏ qua tạo user demo.");
            return;
        }
        List<Demo> demos = List.of(
                new Demo("admin", "Quản trị hệ thống", LoaiNguoiDung.ADMIN, "QLKH", List.of("ADMIN"), false),
                new Demo("qlkh01", "Chuyên viên QLKH", LoaiNguoiDung.QLKH, "QLKH", List.of("QLKH"), false),
                new Demo("bcn_cntt", "BCN Khoa CNTT", LoaiNguoiDung.BCN_KHOA, "CNTT", List.of("BCN_KHOA", "GIANG_VIEN"), false),
                new Demo("gv_a", "Giảng viên A", LoaiNguoiDung.GIANG_VIEN, "CNTT", List.of("GIANG_VIEN", "CHU_NHIEM"), false),
                new Demo("gv_b", "Giảng viên B", LoaiNguoiDung.GIANG_VIEN, "CNTT", List.of("GIANG_VIEN", "THANH_VIEN"), false),
                new Demo("hd_01", "Thành viên HĐ 01", LoaiNguoiDung.HOI_DONG, "CK", List.of("HOI_DONG", "GIANG_VIEN"), false),
                new Demo("hd_02", "Thành viên HĐ 02", LoaiNguoiDung.HOI_DONG, "DIEN", List.of("HOI_DONG", "GIANG_VIEN"), false),
                new Demo("hd_03", "Thành viên HĐ 03", LoaiNguoiDung.HOI_DONG, "XD", List.of("HOI_DONG", "GIANG_VIEN"), false),
                new Demo("hd_04", "Thư ký HĐ 04", LoaiNguoiDung.HOI_DONG, "QLKH", List.of("HOI_DONG", "QLKH"), false),
                new Demo("hd_05", "Phản biện ngoài 05", LoaiNguoiDung.HOI_DONG, null, List.of("HOI_DONG"), true),
                new Demo("bgh", "Hiệu trưởng", LoaiNguoiDung.BGH, "BGH", List.of("BGH"), false),
                new Demo("khtc", "Chuyên viên KH-TC", LoaiNguoiDung.KH_TC, "KHTC", List.of("KH_TC"), false)
        );
        for (Demo d : demos) {
            if (nguoiDungRepository.existsByTenDangNhap(d.u())) continue;
            userService.createUser(new UserService.CreateUserRequest(
                    d.u(), seedPassword, d.name(), d.u() + "@ute.udn.vn", null, d.type(), d.khoa(),
                    null, "TS", null, null, d.external() ? "Đại học Bách khoa – ĐHĐN" : null, null, null,
                    d.external(), d.roles()));
            log.info("Seeded demo user {}", d.u());
        }
        if (dotDangKyRepository.count() == 0) {
            DotDangKy dot = new DotDangKy();
            dot.setTenDot("Đợt đăng ký đề tài cấp Trường năm 2027");
            dot.setNamHoc("2026-2027");
            dot.setCapDeTai(CapDeTai.CAP_TRUONG);
            dot.setNgayBatDau(LocalDate.now().minusDays(1));
            dot.setNgayKetThuc(LocalDate.now().plusMonths(2));
            dot.setTrangThaiMo(true);
            dot.setTaoBoi(nguoiDungRepository.findByTenDangNhap("qlkh01").orElseThrow());
            dotDangKyRepository.save(dot);
        }
    }
}
