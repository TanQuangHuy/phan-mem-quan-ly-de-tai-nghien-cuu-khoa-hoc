package vn.edu.ute.nckh.detai;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import vn.edu.ute.nckh.common.dto.PageResponse;
import vn.edu.ute.nckh.detai.entity.TrangThaiDeTai;
import vn.edu.ute.nckh.security.SecurityUser;

import java.util.Map;
import java.util.List;

@RestController
@RequestMapping("/api/v1/de-tai")
@RequiredArgsConstructor
public class DeTaiController {

    private final DeTaiService deTaiService;
    private final Bm24Service bm24Service;

    @GetMapping
    public PageResponse<DeTaiService.DeTaiDto> list(
            @RequestParam(name = "id_dot", required = false) Long idDot,
            @RequestParam(name = "ma_khoa", required = false) String maKhoa,
            @RequestParam(required = false) TrangThaiDeTai trangThai,
            @RequestParam(required = false) String q,
            @RequestParam(name = "id_chu_nhiem", required = false) Long idChuNhiem,
            @PageableDefault(size = 20, sort = "ngayTao") Pageable pageable,
            @AuthenticationPrincipal SecurityUser actor) {
        return PageResponse.from(deTaiService.list(actor, idDot, maKhoa, trangThai, q, idChuNhiem, pageable));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','QLKH','BGH','BCN_KHOA','GIANG_VIEN','CHU_NHIEM')")
    public DeTaiService.DeTaiDto create(@Valid @RequestBody DeTaiService.ProposalRequest request,
                                        @AuthenticationPrincipal SecurityUser actor) {
        return deTaiService.create(request, actor);
    }

    @GetMapping("/{id}")
    public DeTaiService.DeTaiDto get(@PathVariable Long id, @AuthenticationPrincipal SecurityUser actor) {
        return deTaiService.get(id, actor);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('GIANG_VIEN','CHU_NHIEM','ADMIN','QLKH')")
    public DeTaiService.DeTaiDto update(@PathVariable Long id,
                                        @RequestBody DeTaiService.ProposalRequest request,
                                        @AuthenticationPrincipal SecurityUser actor) {
        return deTaiService.updateDraft(id, request, actor);
    }

    @PostMapping("/{id}/actions/{action}")
    public DeTaiService.DeTaiDto action(@PathVariable Long id, @PathVariable String action,
                                        @RequestBody(required = false) Map<String, Object> payload,
                                        @AuthenticationPrincipal SecurityUser actor) {
        return deTaiService.transition(id, action, payload, actor);
    }

    @GetMapping("/{id}/kinh-phi")
    public List<Bm24Service.KinhPhiLine> getKinhPhi(@PathVariable Long id, @AuthenticationPrincipal SecurityUser actor) {
        return bm24Service.getKinhPhi(id, actor);
    }

    @PutMapping("/{id}/kinh-phi")
    @PreAuthorize("hasAnyRole('GIANG_VIEN','CHU_NHIEM')")
    public List<Bm24Service.KinhPhiLine> putKinhPhi(@PathVariable Long id, @RequestBody List<Bm24Service.KinhPhiLine> lines,
                                                    @AuthenticationPrincipal SecurityUser actor) {
        return bm24Service.putKinhPhi(id, lines, actor);
    }

    @GetMapping("/{id}/thanh-vien")
    public List<Bm24Service.MemberLine> getMembers(@PathVariable Long id, @AuthenticationPrincipal SecurityUser actor) {
        return bm24Service.getThanhVien(id, actor);
    }

    @PutMapping("/{id}/thanh-vien")
    @PreAuthorize("hasAnyRole('GIANG_VIEN','CHU_NHIEM')")
    public List<Bm24Service.MemberLine> putMembers(@PathVariable Long id, @RequestBody List<Bm24Service.MemberLine> members,
                                                   @AuthenticationPrincipal SecurityUser actor) {
        return bm24Service.putThanhVien(id, members, actor);
    }

    @GetMapping("/{id}/tien-do")
    public List<Bm24Service.TimelineLine> getTimeline(@PathVariable Long id, @AuthenticationPrincipal SecurityUser actor) {
        return bm24Service.getTienDo(id, actor);
    }

    @PutMapping("/{id}/tien-do")
    @PreAuthorize("hasAnyRole('GIANG_VIEN','CHU_NHIEM')")
    public List<Bm24Service.TimelineLine> putTimeline(@PathVariable Long id, @RequestBody List<Bm24Service.TimelineLine> lines,
                                                      @AuthenticationPrincipal SecurityUser actor) {
        return bm24Service.putTienDo(id, lines, actor);
    }

    @GetMapping("/{id}/san-pham")
    public List<Bm24Service.ProductLine> getProducts(@PathVariable Long id, @AuthenticationPrincipal SecurityUser actor) {
        return bm24Service.getSanPham(id, actor);
    }

    @PutMapping("/{id}/san-pham")
    @PreAuthorize("hasAnyRole('GIANG_VIEN','CHU_NHIEM')")
    public List<Bm24Service.ProductLine> putProducts(@PathVariable Long id, @RequestBody List<Bm24Service.ProductLine> products,
                                                     @AuthenticationPrincipal SecurityUser actor) {
        return bm24Service.putSanPham(id, products, actor);
    }

    @GetMapping("/{id}/don-vi-phoi-hop")
    public List<Bm24Service.PartnerLine> getPartners(@PathVariable Long id, @AuthenticationPrincipal SecurityUser actor) {
        return bm24Service.getDoiTac(id, actor);
    }

    @PutMapping("/{id}/don-vi-phoi-hop")
    @PreAuthorize("hasAnyRole('GIANG_VIEN','CHU_NHIEM')")
    public List<Bm24Service.PartnerLine> putPartners(@PathVariable Long id, @RequestBody List<Bm24Service.PartnerLine> partners,
                                                     @AuthenticationPrincipal SecurityUser actor) {
        return bm24Service.putDoiTac(id, partners, actor);
    }

    @GetMapping("/{id}/thuyet-minh")
    public Map<String, Object> getProposalDetails(@PathVariable Long id, @AuthenticationPrincipal SecurityUser actor) {
        return bm24Service.getThuyetMinh(id, actor);
    }

    @PutMapping("/{id}/thuyet-minh")
    @PreAuthorize("hasAnyRole('GIANG_VIEN','CHU_NHIEM')")
    public Map<String, Object> putProposalDetails(@PathVariable Long id, @RequestBody Map<String, Object> content,
                                                  @AuthenticationPrincipal SecurityUser actor) {
        return bm24Service.putThuyetMinh(id, content, actor);
    }
}
