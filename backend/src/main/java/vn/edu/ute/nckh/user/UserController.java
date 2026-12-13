package vn.edu.ute.nckh.user;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import vn.edu.ute.nckh.common.dto.PageResponse;
import vn.edu.ute.nckh.security.SecurityUtils;
import vn.edu.ute.nckh.user.entity.TrangThaiNguoiDung;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public UserService.UserDto me() {
        return userService.getById(SecurityUtils.getCurrentUser().getId());
    }

    @PatchMapping("/me")
    public UserService.UserDto updateMe(@RequestBody UserService.UpdateProfileRequest req) {
        return userService.updateProfile(SecurityUtils.getCurrentUser().getId(), req);
    }

    @GetMapping("/users")
    @PreAuthorize("hasAnyRole('ADMIN','QLKH')")
    public PageResponse<UserService.UserDto> list(
            @RequestParam(required = false) String q,
            @RequestParam(name = "ma_khoa", required = false) String maKhoa,
            @RequestParam(name = "vai_tro", required = false) String vaiTro,
            @RequestParam(name = "trang_thai", required = false) TrangThaiNguoiDung trangThai,
            @PageableDefault(size = 20) Pageable pageable) {
        return userService.listUsers(q, maKhoa, vaiTro, trangThai, pageable);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserService.UserDto create(@RequestBody UserService.CreateUserRequest req) {
        return userService.createUser(req);
    }

    @GetMapping("/users/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','QLKH')")
    public UserService.UserDto get(@PathVariable Long id) {
        return userService.getById(id);
    }

    @PatchMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public UserService.UserDto update(@PathVariable Long id, @RequestBody UserService.UpdateUserRequest req) {
        return userService.updateUser(id, req);
    }

    @PutMapping("/users/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public UserService.UserDto roles(@PathVariable Long id, @RequestBody List<String> roles) {
        return userService.updateRoles(id, roles);
    }

    @PostMapping("/users/import")
    @PreAuthorize("hasRole('ADMIN')")
    public Map<String, Object> importUsers(@RequestParam("file") MultipartFile file,
                                           @RequestParam(name = "defaultPassword", required = false) String pw) {
        return userService.importFromExcel(file, pw);
    }
}
