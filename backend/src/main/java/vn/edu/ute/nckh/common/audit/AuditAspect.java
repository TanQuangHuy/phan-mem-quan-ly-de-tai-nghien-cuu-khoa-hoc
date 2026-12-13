package vn.edu.ute.nckh.common.audit;

import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditService auditService;

    @Around("@annotation(audited)")
    public Object aroundAudited(ProceedingJoinPoint pjp, Audited audited) throws Throwable {
        Object result = pjp.proceed();
        String entityId = extractId(result, pjp.getArgs());
        Map<String, Object> details = new LinkedHashMap<>();
        details.put("method", pjp.getSignature().getName());
        if (entityId != null) {
            details.put("entityId", entityId);
        }
        auditService.log(audited.action(), audited.entity(), entityId, details);
        return result;
    }

    private String extractId(Object result, Object[] args) {
        if (result != null) {
            for (String getter : new String[]{"id", "getId", "idDeTai", "getIdDeTai", "idDot", "getIdDot",
                    "idHoiDong", "getIdHoiDong", "idQuyetDinh", "getIdQuyetDinh", "idHopDong", "getIdHopDong",
                    "idBaoCao", "getIdBaoCao", "idYeuCau", "getIdYeuCau", "idTaiLieu", "getIdTaiLieu",
                    "idNguoiDung", "getIdNguoiDung", "maKhoa", "getMaKhoa"}) {
                try {
                    Method m = result.getClass().getMethod(getter);
                    Object val = m.invoke(result);
                    if (val != null) {
                        return String.valueOf(val);
                    }
                } catch (Exception ignored) {
                }
            }
        }
        if (args != null && args.length > 0 && (args[0] instanceof Long || args[0] instanceof String)) {
            return String.valueOf(args[0]);
        }
        return null;
    }
}
