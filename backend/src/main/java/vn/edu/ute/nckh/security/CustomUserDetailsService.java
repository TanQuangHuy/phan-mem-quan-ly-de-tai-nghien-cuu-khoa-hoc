package vn.edu.ute.nckh.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ute.nckh.user.NguoiDungRepository;
import vn.edu.ute.nckh.user.NguoiDungVaiTroRepository;
import vn.edu.ute.nckh.user.entity.NguoiDung;
import vn.edu.ute.nckh.user.entity.TrangThaiNguoiDung;

import java.util.LinkedHashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final NguoiDungRepository nguoiDungRepository;
    private final NguoiDungVaiTroRepository nguoiDungVaiTroRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        NguoiDung user = nguoiDungRepository.findByTenDangNhap(username)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy người dùng: " + username));
        return toSecurityUser(user);
    }

    @Transactional(readOnly = true)
    public SecurityUser loadUserById(Long userId) {
        NguoiDung user = nguoiDungRepository.findById(userId)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy ID người dùng: " + userId));
        return toSecurityUser(user);
    }

    public SecurityUser toSecurityUser(NguoiDung user) {
        Set<String> roles = new LinkedHashSet<>();
        nguoiDungVaiTroRepository.findByNguoiDung_IdNguoiDung(user.getIdNguoiDung())
                .forEach(ndvt -> roles.add(ndvt.getVaiTro().getMaVaiTro()));
        if (roles.isEmpty() && user.getLoaiNguoiDung() != null) {
            roles.add(user.getLoaiNguoiDung().name());
        }
        String maKhoa = user.getKhoa() != null ? user.getKhoa().getMaKhoa() : null;
        boolean active = user.getTrangThai() == null || user.getTrangThai() == TrangThaiNguoiDung.ACTIVE;
        return new SecurityUser(
                user.getIdNguoiDung(),
                user.getTenDangNhap(),
                user.getMatKhauHash(),
                user.getHoTen(),
                user.getEmail(),
                maKhoa,
                user.getLoaiNguoiDung() != null ? user.getLoaiNguoiDung().name() : null,
                active,
                roles
        );
    }
}
