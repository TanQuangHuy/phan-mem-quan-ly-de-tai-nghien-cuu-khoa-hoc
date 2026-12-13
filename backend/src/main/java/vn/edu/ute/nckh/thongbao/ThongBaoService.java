package vn.edu.ute.nckh.thongbao;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.ute.nckh.common.dto.PageResponse;
import vn.edu.ute.nckh.common.exception.BusinessException;
import vn.edu.ute.nckh.detai.entity.DeTai;
import vn.edu.ute.nckh.thongbao.entity.ThongBao;
import vn.edu.ute.nckh.user.NguoiDungRepository;
import vn.edu.ute.nckh.user.NguoiDungVaiTroRepository;
import vn.edu.ute.nckh.user.entity.NguoiDung;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class ThongBaoService {

    private final ThongBaoRepository thongBaoRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final NguoiDungVaiTroRepository nguoiDungVaiTroRepository;
    private final Environment environment;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    public record ThongBaoDto(
            Long idThongBao,
            Long idDeTai,
            String maDeTai,
            String loai,
            String tieuDe,
            String noiDung,
            Boolean daDoc,
            LocalDateTime ngayTao
    ) {
        public static ThongBaoDto from(ThongBao tb) {
            return new ThongBaoDto(
                    tb.getIdThongBao(),
                    tb.getDeTai() != null ? tb.getDeTai().getIdDeTai() : null,
                    tb.getDeTai() != null ? tb.getDeTai().getMaDeTai() : null,
                    tb.getLoai(),
                    tb.getTieuDe(),
                    tb.getNoiDung(),
                    tb.getDaDoc(),
                    tb.getNgayTao()
            );
        }
    }

    @Transactional
    public void notifyUser(NguoiDung recipient, DeTai deTai, String loai, String tieuDe, String noiDung) {
        if (recipient == null) {
            return;
        }
        ThongBao tb = new ThongBao();
        tb.setNguoiNhan(recipient);
        tb.setDeTai(deTai);
        tb.setLoai(loai);
        tb.setTieuDe(tieuDe);
        tb.setNoiDung(noiDung);
        tb.setDaDoc(false);
        tb.setDaGuiEmail(sendEmailOrLog(recipient.getEmail(), tieuDe, noiDung));
        thongBaoRepository.save(tb);
    }

    @Transactional
    public void notifyUsersByIds(Collection<Long> userIds, DeTai deTai, String loai, String tieuDe, String noiDung) {
        if (userIds == null || userIds.isEmpty()) {
            return;
        }
        for (NguoiDung u : nguoiDungRepository.findAllById(new LinkedHashSet<>(userIds))) {
            notifyUser(u, deTai, loai, tieuDe, noiDung);
        }
    }

    @Transactional
    public void notifyRoles(Collection<String> roles, String maKhoaFilter, DeTai deTai, String loai, String tieuDe, String noiDung) {
        Set<Long> seen = new LinkedHashSet<>();
        nguoiDungVaiTroRepository.findByVaiTro_MaVaiTroIn(roles).forEach(ndvt -> {
            NguoiDung u = ndvt.getNguoiDung();
            if (maKhoaFilter != null) {
                if (u.getKhoa() == null || !maKhoaFilter.equals(u.getKhoa().getMaKhoa())) {
                    return;
                }
            }
            if (seen.add(u.getIdNguoiDung())) {
                notifyUser(u, deTai, loai, tieuDe, noiDung);
            }
        });
    }

    private boolean sendEmailOrLog(String toEmail, String subject, String body) {
        boolean isDev = Arrays.asList(environment.getActiveProfiles()).contains("dev");
        if (isDev || mailSender == null || toEmail == null || toEmail.isBlank()) {
            log.info("[MAIL-LOG] To={} | Subject={}", toEmail, subject);
            return false;
        }
        try {
            SimpleMailMessage msg = new SimpleMailMessage();
            msg.setTo(toEmail);
            msg.setSubject("[UTE-NCKH] " + subject);
            msg.setText(body != null ? body : subject);
            mailSender.send(msg);
            return true;
        } catch (Exception ex) {
            log.warn("Không gửi được email tới {}: {}", toEmail, ex.getMessage());
            return false;
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<ThongBaoDto> listMyNotifications(Long userId, Pageable pageable) {
        Page<ThongBaoDto> page = thongBaoRepository
                .findByNguoiNhan_IdNguoiDungOrderByNgayTaoDesc(userId, pageable)
                .map(ThongBaoDto::from);
        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public long countUnread(Long userId) {
        return thongBaoRepository.countByNguoiNhan_IdNguoiDungAndDaDocFalse(userId);
    }

    @Transactional
    public ThongBaoDto markRead(Long idThongBao, Long userId) {
        ThongBao tb = thongBaoRepository.findById(idThongBao)
                .orElseThrow(() -> new BusinessException("NOT_FOUND_404", "Không tìm thấy thông báo", HttpStatus.NOT_FOUND));
        if (!tb.getNguoiNhan().getIdNguoiDung().equals(userId)) {
            throw new BusinessException("SCOPE_403", "Không được thao tác thông báo của người khác", HttpStatus.FORBIDDEN);
        }
        tb.setDaDoc(true);
        return ThongBaoDto.from(tb);
    }

    @Transactional
    public int markAllRead(Long userId) {
        return thongBaoRepository.markAllAsRead(userId);
    }
}
