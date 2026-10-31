
package football_shop_backend.repository;

import football_shop_backend.entity.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.List;

@Repository
public class UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<User> userRowMapper = (rs, rowNum) -> {
        User user = new User();

        user.setUserId(rs.getInt("UserId"));
        user.setFullName(rs.getString("FullName"));
        user.setEmail(rs.getString("Email"));
        user.setPasswordHash(rs.getString("PasswordHash"));
        user.setPhone(rs.getString("Phone"));
        user.setRole(rs.getString("Role"));
        user.setIsActive(rs.getBoolean("IsActive"));
        user.setCreatedAt(
            rs.getTimestamp("CreatedAt").toLocalDateTime()
        );

        if (rs.getTimestamp("UpdatedAt") != null) {
            user.setUpdatedAt(
                rs.getTimestamp("UpdatedAt").toLocalDateTime()
            );
        }

        return user;
    };

    public Optional<User> findByEmail(String email) {
        String sql = """
            SELECT *
            FROM Users
            WHERE Email = ?
        """;

        return jdbcTemplate.query(
            sql,
            userRowMapper,
            email
        ).stream().findFirst();
    }

    public boolean existsByEmail(String email) {
        String sql = """
            SELECT COUNT(*)
            FROM Users
            WHERE Email = ?
        """;

        Integer count = jdbcTemplate.queryForObject(
            sql,
            Integer.class,
            email
        );

        return count != null && count > 0;
    }
    // ADMIN: Lấy danh sách tất cả tài khoản
public List<User> findAll() {

    String sql = """
        SELECT *
        FROM Users
        ORDER BY CreatedAt DESC
        """;

    return jdbcTemplate.query(sql, userRowMapper);
}

// ADMIN: Tìm tài khoản theo ID
public Optional<User> findById(Integer userId) {

    String sql = """
        SELECT *
        FROM Users
        WHERE UserId = ?
        """;

    return jdbcTemplate.query(
        sql,
        userRowMapper,
        userId
    ).stream().findFirst();
}

// ADMIN: Cập nhật trạng thái tài khoản
public boolean updateUserStatus(
        Integer userId,
        boolean isActive) {

    String sql = """
        UPDATE Users
        SET IsActive = ?,
            UpdatedAt = SYSDATETIME()
        WHERE UserId = ?
        """;

    int rowsAffected = jdbcTemplate.update(
        sql,
        isActive,
        userId
    );

    return rowsAffected > 0;
}
}
