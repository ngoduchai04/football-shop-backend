
package football_shop_backend.service;

import football_shop_backend.repository.UserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import football_shop_backend.entity.User;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            JdbcTemplate jdbcTemplate,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(
            String fullName,
            String email,
            String rawPassword,
            String phone) {

        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                "Email đã được đăng ký"
            );
        }

        String passwordHash =
            passwordEncoder.encode(rawPassword);

        String sql = """
            INSERT INTO Users
                (FullName, Email, PasswordHash, Phone, Role, IsActive)
            VALUES
                (?, ?, ?, ?, 'USER', 1)
        """;

        jdbcTemplate.update(
            sql,
            fullName,
            email,
            passwordHash,
            phone
        );
    }

    // ADMIN: Lấy danh sách tất cả người dùng
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // ADMIN: Xem chi tiết người dùng
    public User getUserById(Integer userId) {

        return userRepository.findById(userId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Tài khoản không tồn tại"
                )
            );
    }

    // ADMIN: Khóa tài khoản
    public void lockUser(Integer userId, String currentAdminEmail) {

        User user = getUserById(userId);

        // Không cho ADMIN tự khóa tài khoản của mình
        if (user.getEmail().equalsIgnoreCase(currentAdminEmail)) {
            throw new IllegalArgumentException(
                "Không thể khóa tài khoản đang đăng nhập"
            );
        }

        // Không cho khóa tài khoản ADMIN khác
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new IllegalArgumentException(
                "Không thể khóa tài khoản ADMIN"
            );
        }

        userRepository.updateUserStatus(userId, false);
    }

    // ADMIN: Mở khóa tài khoản
    public void unlockUser(Integer userId) {

        User user = getUserById(userId);

        // Chỉ mở khóa tài khoản USER
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new IllegalArgumentException(
                "Không thể thay đổi trạng thái tài khoản ADMIN"
            );
        }

        userRepository.updateUserStatus(userId, true);
    }
}
