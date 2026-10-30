
package football_shop_backend.controller;

import football_shop_backend.dto.AuthResponse;
import football_shop_backend.dto.LoginRequest;
import football_shop_backend.dto.RegisterRequest;
import football_shop_backend.entity.User;
import football_shop_backend.service.InvalidCredentialsException;
import football_shop_backend.service.JwtService;
import football_shop_backend.service.UserService;
import football_shop_backend.repository.UserRepository;


import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            UserService userService,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userService = userService;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(
            @Valid @RequestBody RegisterRequest request) {

        userService.register(
            request.getFullName(),
            request.getEmail(),
            request.getPassword(),
            request.getPhone()
        );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(Map.of(
                "message", "Đăng ký tài khoản thành công"
            ));
    }

    
@PostMapping("/login")
public ResponseEntity<?> login(
        @Valid @RequestBody LoginRequest request) {

    User user = userRepository.findByEmail(request.getEmail())
        .orElseThrow(InvalidCredentialsException::new);

    if (!Boolean.TRUE.equals(user.getIsActive())
            || !passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash()
            )) {

        throw new InvalidCredentialsException();
    }

    String token = jwtService.generateToken(
        user.getUserId(),
        user.getEmail(),
        user.getRole()
    );

    AuthResponse response = new AuthResponse(
        token,
        user.getUserId(),
        user.getFullName(),
        user.getEmail(),
        user.getRole()
    );

    return ResponseEntity.ok(response);
}

}
