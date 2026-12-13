package vn.edu.ute.nckh.tailieu;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.ute.nckh.security.SecurityUser;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class TaiLieuController {

    private final TaiLieuService taiLieuService;

    @GetMapping("/api/v1/de-tai/{id}/tai-lieu")
    public List<TaiLieuService.TaiLieuDto> list(@PathVariable Long id,
                                                @RequestParam(name = "ma_bieu_mau", required = false) String maBieuMau,
                                                @AuthenticationPrincipal SecurityUser actor) {
        return taiLieuService.list(id, maBieuMau, actor);
    }

    @PostMapping(value = "/api/v1/de-tai/{id}/tai-lieu", consumes = "multipart/form-data")
    public TaiLieuService.TaiLieuDto upload(@PathVariable Long id,
                                            @RequestParam(name = "ma_bieu_mau") String maBieuMau,
                                            @RequestPart("file") MultipartFile file,
                                            @AuthenticationPrincipal SecurityUser actor) {
        return taiLieuService.upload(id, maBieuMau, file, actor);
    }

    @GetMapping("/api/v1/tai-lieu/{id}/download")
    public ResponseEntity<InputStreamResource> download(@PathVariable Long id,
                                                         @AuthenticationPrincipal SecurityUser actor) {
        return taiLieuService.download(id, actor);
    }
}
