package vn.edu.ute.nckh.common.audit;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import vn.edu.ute.nckh.nhatky.NhatKyHeThongRepository;
import vn.edu.ute.nckh.nhatky.entity.NhatKyHeThong;
import vn.edu.ute.nckh.security.SecurityUtils;
import vn.edu.ute.nckh.user.NguoiDungRepository;

import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditService {

    private final NhatKyHeThongRepository nhatKyRepository;
    private final NguoiDungRepository nguoiDungRepository;

    @Transactional
    public void log(String hanhDong, String tenThucThe, String idThucThe, Map<String, Object> chiTiet) {
        Long userId = SecurityUtils.getCurrentUserIdOrNull();
        saveAuditEntry(userId, hanhDong, tenThucThe, idThucThe, resolveClientIp(), chiTiet);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logIndependent(Long userId, String hanhDong, String tenThucThe, String idThucThe, Map<String, Object> chiTiet) {
        saveAuditEntry(userId, hanhDong, tenThucThe, idThucThe, resolveClientIp(), chiTiet);
    }

    private void saveAuditEntry(
            Long userId,
            String hanhDong,
            String tenThucThe,
            String idThucThe,
            String ip,
            Map<String, Object> chiTiet
    ) {
        try {
            NhatKyHeThong entry = new NhatKyHeThong();
            if (userId != null) {
                nguoiDungRepository.findById(userId).ifPresent(entry::setNguoiDung);
            }
            entry.setHanhDong(hanhDong);
            entry.setTenThucThe(tenThucThe);
            entry.setIdThucThe(idThucThe);
            entry.setDiaChiIp(ip);
            entry.setChiTiet(chiTiet);
            nhatKyRepository.save(entry);
        } catch (Exception ex) {
            log.warn("Không thể ghi nhật ký hệ thống ({}/{}): {}", hanhDong, tenThucThe, ex.getMessage());
        }
    }

    public static String resolveClientIp() {
        RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
        if (attrs instanceof ServletRequestAttributes sra) {
            HttpServletRequest req = sra.getRequest();
            String xff = req.getHeader("X-Forwarded-For");
            if (xff != null && !xff.isBlank()) {
                return xff.split(",")[0].trim();
            }
            return req.getRemoteAddr();
        }
        return "SYSTEM";
    }
}
