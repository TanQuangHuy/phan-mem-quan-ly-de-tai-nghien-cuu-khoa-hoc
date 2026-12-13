package vn.edu.ute.nckh.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import vn.edu.ute.nckh.common.audit.AuditService;
import vn.edu.ute.nckh.common.exception.BusinessException;
import vn.edu.ute.nckh.security.*;
import vn.edu.ute.nckh.user.NguoiDungRepository;
import vn.edu.ute.nckh.user.UserService;
import vn.edu.ute.nckh.user.entity.NguoiDung;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final NguoiDungRepository nguoiDungRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwt;
    private final CustomUserDetailsService userDetailsService;
    private final LoginRateLimiter rateLimiter;
    private final AuditService auditService;
    private final UserService userService;

    public record LoginRequest(@NotBlank String ten_dang_nhap, @NotBlank String mat_khau) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record ChangePasswordRequest(@NotBlank String matKhauCu, @NotBlank String matKhauMoi) {}
    public record TokenResponse(String accessToken, String refreshToken, UserService.UserDto user, Object roles) {}

    @PostMapping("/login")
    @Transactional(readOnly = true)
    public TokenResponse login(@Valid @RequestBody LoginRequest req) {
        rateLimiter.checkRateLimit(AuditService.resolveClientIp() + "|" + req.ten_dang_nhap());
        NguoiDung u = nguoiDungRepository.findByTenDangNhap(req.ten_dang_nhap()).orElse(null);
        if (u == null || !passwordEncoder.matches(req.mat_khau(), u.getMatKhauHash())) {
            auditService.logIndependent(u != null ? u.getIdNguoiDung() : null, "LOGIN_FAILED", "nguoi_dung",
                    req.ten_dang_nhap(), Map.of("username", req.ten_dang_nhap()));
            throw new BusinessException("AUTH_401", "Tên đăng nhập hoặc mật khẩu không đúng", HttpStatus.UNAUTHORIZED);
        }
        SecurityUser su = userDetailsService.toSecurityUser(u);
        if (!su.isEnabled()) {
            throw new BusinessException("AUTH_401", "Tài khoản đã bị khóa", HttpStatus.UNAUTHORIZED);
        }
        auditService.logIndependent(u.getIdNguoiDung(), "LOGIN_SUCCESS", "nguoi_dung",
                String.valueOf(u.getIdNguoiDung()), Map.of("username", u.getTenDangNhap()));
        return new TokenResponse(jwt.generateAccessToken(su), jwt.generateRefreshToken(su), userService.toDto(u), su.getRoles());
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@Valid @RequestBody RefreshRequest req) {
        try {
            Long id = jwt.validateAndGetUserId(req.refreshToken(), "refresh");
            SecurityUser su = userDetailsService.loadUserById(id);
            return new TokenResponse(jwt.generateAccessToken(su), jwt.generateRefreshToken(su), userService.getById(id), su.getRoles());
        } catch (Exception e) {
            throw new BusinessException("AUTH_401", "Refresh token không hợp lệ", HttpStatus.UNAUTHORIZED);
        }
    }

    @PostMapping("/logout")
    public Map<String, String> logout() {
        return Map.of("status", "OK");
    }

    @PostMapping("/change-password")
    @Transactional
    public Map<String, String> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        NguoiDung u = nguoiDungRepository.findById(SecurityUtils.getCurrentUser().getId()).orElseThrow();
        if (!passwordEncoder.matches(req.matKhauCu(), u.getMatKhauHash())) {
            throw new BusinessException("VALIDATION_422", "Mật khẩu cũ không đúng", HttpStatus.UNPROCESSABLE_ENTITY);
        }
        if (req.matKhauMoi().length() < 8) {
            throw new BusinessException("VALIDATION_422", "Mật khẩu mới tối thiểu 8 ký tự", HttpStatus.UNPROCESSABLE_ENTITY);
        }
        u.setMatKhauHash(passwordEncoder.encode(req.matKhauMoi()));
        auditService.log("CHANGE_PASSWORD", "nguoi_dung", String.valueOf(u.getIdNguoiDung()), Map.of());
        return Map.of("status", "OK");
    }

    // ASSUMPTION: quên mật khẩu chỉ ghi nhận yêu cầu; QLKH/ADMIN đặt lại qua PATCH /users/{id}.
    @PostMapping("/forgot-password")
    public Map<String, String> forgot(@RequestBody Map<String, String> body) {
        auditService.logIndependent(null, "FORGOT_PASSWORD_REQUEST", "nguoi_dung", body.get("email"), Map.of());
        return Map.of("status", "OK", "message", "Yêu cầu đã được ghi nhận, vui lòng liên hệ quản trị viên.");
    }
}
