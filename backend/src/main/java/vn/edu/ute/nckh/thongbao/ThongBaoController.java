package vn.edu.ute.nckh.thongbao;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.edu.ute.nckh.common.dto.PageResponse;
import vn.edu.ute.nckh.security.SecurityUtils;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/thong-bao")
@RequiredArgsConstructor
public class ThongBaoController {

    private final ThongBaoService thongBaoService;

    @GetMapping
    public PageResponse<ThongBaoService.ThongBaoDto> list(@PageableDefault(size = 20) Pageable pageable) {
        Long userId = SecurityUtils.getCurrentUser().getId();
        return thongBaoService.listMyNotifications(userId, pageable);
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount() {
        Long userId = SecurityUtils.getCurrentUser().getId();
        return Map.of("unreadCount", thongBaoService.countUnread(userId));
    }

    @PatchMapping("/{id}/doc")
    public ThongBaoService.ThongBaoDto markRead(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUser().getId();
        return thongBaoService.markRead(id, userId);
    }

    @PostMapping("/doc-tat-ca")
    public Map<String, Integer> markAllRead() {
        Long userId = SecurityUtils.getCurrentUser().getId();
        return Map.of("updated", thongBaoService.markAllRead(userId));
    }
}
