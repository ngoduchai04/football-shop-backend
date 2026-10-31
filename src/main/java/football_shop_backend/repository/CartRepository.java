
package football_shop_backend.repository;

import football_shop_backend.entity.Cart;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class CartRepository {

    private final JdbcTemplate jdbcTemplate;

    public CartRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Cart> cartRowMapper = (rs, rowNum) -> {
        Cart cart = new Cart();

        cart.setCartId(rs.getInt("CartId"));
        cart.setUserId(rs.getInt("UserId"));
        cart.setCreatedAt(
            rs.getTimestamp("CreatedAt").toLocalDateTime()
        );

        if (rs.getTimestamp("UpdatedAt") != null) {
            cart.setUpdatedAt(
                rs.getTimestamp("UpdatedAt").toLocalDateTime()
            );
        }

        return cart;
    };

    // Tìm giỏ hàng theo UserId
    public Optional<Cart> findByUserId(Integer userId) {

        String sql = """
            SELECT CartId, UserId, CreatedAt, UpdatedAt
            FROM Carts
            WHERE UserId = ?
            """;

        List<Cart> carts = jdbcTemplate.query(
            sql,
            cartRowMapper,
            userId
        );

        return carts.stream().findFirst();
    }

    // Tạo giỏ hàng mới cho người dùng
    public Cart createCart(Integer userId) {

        String sql = """
            INSERT INTO Carts (UserId)
            OUTPUT
                INSERTED.CartId,
                INSERTED.UserId,
                INSERTED.CreatedAt,
                INSERTED.UpdatedAt
            VALUES (?)
            """;

        return jdbcTemplate.queryForObject(
            sql,
            cartRowMapper,
            userId
        );
    }
}
