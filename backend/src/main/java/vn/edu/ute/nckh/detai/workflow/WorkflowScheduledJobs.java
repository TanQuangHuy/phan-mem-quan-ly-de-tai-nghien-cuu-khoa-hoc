package vn.edu.ute.nckh.detai.workflow;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ute.nckh.common.audit.AuditService;
import vn.edu.ute.nckh.dotdangky.DotDangKyRepository;
import vn.edu.ute.nckh.dotdangky.entity.DotDangKy;
import vn.edu.ute.nckh.detai.DeTaiRepository;
import vn.edu.ute.nckh.detai.entity.DeTai;
import vn.edu.ute.nckh.detai.entity.TrangThaiDeTai;

import java.time.LocalDate;
import java.util.Map;

/** Jobs bắt buộc theo WORKFLOW.md §6. */
@Component
@RequiredArgsConstructor
@Slf4j
public class WorkflowScheduledJobs {

    private final DotDangKyRepository dotDangKyRepository;
    private final DeTaiRepository deTaiRepository;
    private final DeTaiWorkflowService workflowService;
    private final AuditService auditService;

    @Scheduled(cron = "0 0 1 * * *", zone = "Asia/Ho_Chi_Minh")
    public void expireUnsignedContracts() {
        for (DeTai deTai : deTaiRepository.findByTrangThai(TrangThaiDeTai.SELECTION_APPROVED)) {
            try {
                // actor null identifies the scheduled system action; timeout guard rechecks the deadline under row lock.
                workflowService.transition(deTai.getIdDeTai(), "contract_timeout", null, Map.of());
            } catch (RuntimeException exception) {
                log.debug("Bỏ qua timeout hợp đồng đề tài {}: {}", deTai.getIdDeTai(), exception.getMessage());
            }
        }
    }

    @Scheduled(cron = "0 5 1 * * *", zone = "Asia/Ho_Chi_Minh")
    @Transactional
    public void closeExpiredRegistrationPeriods() {
        var expired = dotDangKyRepository.findByTrangThaiMoTrueAndNgayKetThucBefore(LocalDate.now());
        for (DotDangKy period : expired) {
            period.setTrangThaiMo(Boolean.FALSE);
            auditService.log("AUTO_CLOSE_DOT_DANG_KY", "dot_dang_ky", String.valueOf(period.getIdDot()),
                    Map.of("ngayKetThuc", period.getNgayKetThuc().toString()));
        }
        if (!expired.isEmpty()) {
            dotDangKyRepository.saveAll(expired);
            log.info("Đã tự đóng {} đợt đăng ký hết hạn", expired.size());
        }
    }
}
