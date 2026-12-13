package vn.edu.ute.nckh.dotdangky;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.ute.nckh.common.dto.PageResponse;
import vn.edu.ute.nckh.dotdangky.entity.CapDeTai;
import vn.edu.ute.nckh.security.SecurityUser;

@RestController
@RequestMapping("/api/v1/dot-dang-ky")
@RequiredArgsConstructor
public class DotDangKyController {

    private final DotDangKyService service;

    @GetMapping
    public PageResponse<DotDangKyService.DotDto> list(
            @RequestParam(name = "cap_de_tai", required = false) CapDeTai cap,
            @RequestParam(name = "nam_hoc", required = false) String namHoc,
            @RequestParam(name = "dang_mo", required = false) Boolean dangMo,
            @PageableDefault(size = 20, sort = "ngayBatDau,desc") Pageable pageable) {
        return PageResponse.from(service.list(cap, namHoc, dangMo, pageable));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','QLKH')")
    public DotDangKyService.DotDto create(@RequestBody DotDangKyService.DotRequest request,
                                          @AuthenticationPrincipal SecurityUser actor) {
        return service.create(request, actor);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','QLKH')")
    public DotDangKyService.DotDto update(@PathVariable Long id, @RequestBody DotDangKyService.DotRequest request) {
        return service.update(id, request);
    }

    @PostMapping("/{id}/dong")
    @PreAuthorize("hasAnyRole('ADMIN','QLKH')")
    public DotDangKyService.DotDto close(@PathVariable Long id) {
        return service.close(id);
    }

    @PostMapping("/{id}/mo")
    @PreAuthorize("hasAnyRole('ADMIN','QLKH')")
    public DotDangKyService.DotDto open(@PathVariable Long id) {
        return service.open(id);
    }
}
