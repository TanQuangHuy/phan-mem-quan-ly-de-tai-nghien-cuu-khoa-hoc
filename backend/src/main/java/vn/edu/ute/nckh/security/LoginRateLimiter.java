package vn.edu.ute.nckh.security;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import vn.edu.ute.nckh.common.exception.BusinessException;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LoginRateLimiter {

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public void checkRateLimit(String key) {
        Bucket bucket = buckets.computeIfAbsent(key, k -> Bucket.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(10)
                        .refillIntervally(10, Duration.ofMinutes(1))
                        .build())
                .build());
        if (!bucket.tryConsume(1)) {
            throw new BusinessException(
                    "RATE_LIMIT_429",
                    "Quá nhiều lần đăng nhập thất bại. Vui lòng thử lại sau 1 phút.",
                    HttpStatus.TOO_MANY_REQUESTS
            );
        }
    }
}
