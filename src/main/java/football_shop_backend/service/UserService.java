
package football_shop_backend.service;

import football_shop_backend.repository.UserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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
}
