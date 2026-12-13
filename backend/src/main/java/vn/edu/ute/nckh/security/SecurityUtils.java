package vn.edu.ute.nckh.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import vn.edu.ute.nckh.common.exception.BusinessException;

import java.util.Optional;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static Optional<SecurityUser> findCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof SecurityUser su) {
            return Optional.of(su);
        }
        return Optional.empty();
    }

    public static SecurityUser getCurrentUser() {
        return findCurrentUser()
                .orElseThrow(() -> new BusinessException("AUTH_401", "Yêu cầu đăng nhập", HttpStatus.UNAUTHORIZED));
    }

    public static Long getCurrentUserIdOrNull() {
        return findCurrentUser().map(SecurityUser::getId).orElse(null);
    }
}
