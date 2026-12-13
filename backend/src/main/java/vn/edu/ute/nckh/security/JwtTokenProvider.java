package vn.edu.ute.nckh.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Date;

@Component
@Slf4j
public class JwtTokenProvider {

    @Value("${app.jwt.secret:}")
    private String configuredSecret;

    @Value("${app.jwt.access-expiration-ms:28800000}")
    private long accessExpirationMs;

    @Value("${app.jwt.refresh-expiration-ms:604800000}")
    private long refreshExpirationMs;

    private SecretKey secretKey;

    @PostConstruct
    void init() {
        if (configuredSecret == null || configuredSecret.isBlank() || configuredSecret.length() < 32) {
            log.warn("JWT_SECRET chưa cấu hình hoặc < 32 ký tự; sinh khóa ngẫu nhiên tạm thời cho phiên chạy này.");
            byte[] randomBytes = new byte[64];
            new SecureRandom().nextBytes(randomBytes);
            this.secretKey = Keys.hmacShaKeyFor(randomBytes);
        } else {
            this.secretKey = Keys.hmacShaKeyFor(configuredSecret.getBytes(StandardCharsets.UTF_8));
        }
    }

    public String generateAccessToken(SecurityUser user) {
        return buildToken(user, accessExpirationMs, "access");
    }

    public String generateRefreshToken(SecurityUser user) {
        return buildToken(user, refreshExpirationMs, "refresh");
    }

    private String buildToken(SecurityUser user, long ttlMs, String type) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + ttlMs);
        return Jwts.builder()
                .subject(String.valueOf(user.getId()))
                .claim("username", user.getUsername())
                .claim("roles", user.getRoles())
                .claim("type", type)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public Long validateAndGetUserId(String token, String expectedType) {
        Claims claims = parseClaims(token);
        String type = claims.get("type", String.class);
        if (!expectedType.equals(type)) {
            throw new IllegalArgumentException("Loại token không hợp lệ");
        }
        return Long.parseLong(claims.getSubject());
    }
}
