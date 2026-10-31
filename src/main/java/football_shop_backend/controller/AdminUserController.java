package football_shop_backend.controller;

import football_shop_backend.dto.UserResponse;
import football_shop_backend.entity.User;
import football_shop_backend.service.UserService;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    // ADMIN: Xem danh sách người dùng
    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        List<UserResponse> users = userService.getAllUsers()
            .stream()
            .map(UserResponse::new)
            .toList();

        return ResponseEntity.ok(users);
    }

    // ADMIN: Xem chi tiết người dùng
    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Integer userId) {

        User user = userService.getUserById(userId);

        return ResponseEntity.ok(
            new UserResponse(user)
        );
    }

    // ADMIN: Khóa tài khoản
    @PutMapping("/{userId}/lock")
    public ResponseEntity<String> lockUser(
            @PathVariable Integer userId,
            Authentication authentication) {

        userService.lockUser(
            userId,
            authentication.getName()
        );

        return ResponseEntity.ok(
            "Khóa tài khoản thành công"
        );
    }

    // ADMIN: Mở khóa tài khoản
    @PutMapping("/{userId}/unlock")
    public ResponseEntity<String> unlockUser(
            @PathVariable Integer userId) {

        userService.unlockUser(userId);

        return ResponseEntity.ok(
            "Mở khóa tài khoản thành công"
        );
    }
}