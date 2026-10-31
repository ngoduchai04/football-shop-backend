
package football_shop_backend.repository;

import football_shop_backend.entity.CartItem;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import football_shop_backend.dto.CartItemResponse;
import java.math.BigDecimal;

@Repository
public class CartItemRepository {

    private final JdbcTemplate jdbcTemplate;

    public CartItemRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<CartItem> cartItemRowMapper = (rs, rowNum) -> {
        CartItem item = new CartItem();

        item.setCartItemId(rs.getInt("CartItemId"));
        item.setCartId(rs.getInt("CartId"));
        item.setVariantId(rs.getInt("VariantId"));
        item.setQuantity(rs.getInt("Quantity"));

        item.setCreatedAt(
            rs.getTimestamp("CreatedAt").toLocalDateTime()
        );

        if (rs.getTimestamp("UpdatedAt") != null) {
            item.setUpdatedAt(
                rs.getTimestamp("UpdatedAt").toLocalDateTime()
            );
        }

        return item;
    };

    // Lấy danh sách sản phẩm trong giỏ hàng
    public List<CartItem> findByCartId(Integer cartId) {

        String sql = """
            SELECT CartItemId, CartId, VariantId,
                   Quantity, CreatedAt, UpdatedAt
            FROM CartItems
            WHERE CartId = ?
            ORDER BY CartItemId DESC
            """;

        return jdbcTemplate.query(
            sql,
            cartItemRowMapper,
            cartId
        );
    }

    // Tìm sản phẩm theo CartId và VariantId
    public CartItem findByCartIdAndVariantId(
            Integer cartId,
            Integer variantId) {

        String sql = """
            SELECT CartItemId, CartId, VariantId,
                   Quantity, CreatedAt, UpdatedAt
            FROM CartItems
            WHERE CartId = ? AND VariantId = ?
            """;

        List<CartItem> items = jdbcTemplate.query(
            sql,
            cartItemRowMapper,
            cartId,
            variantId
        );

        return items.isEmpty() ? null : items.get(0);
    }
    // Tìm sản phẩm theo CartId và CartItemId
public CartItem findByCartIdAndItemId(
        Integer cartId,
        Integer cartItemId) {

    String sql = """
        SELECT CartItemId, CartId, VariantId,
               Quantity, CreatedAt, UpdatedAt
        FROM CartItems
        WHERE CartId = ? AND CartItemId = ?
        """;

    List<CartItem> items = jdbcTemplate.query(
        sql,
        cartItemRowMapper,
        cartId,
        cartItemId
    );

    return items.isEmpty() ? null : items.get(0);
}

    // Thêm sản phẩm vào giỏ hàng
    public CartItem addItem(
            Integer cartId,
            Integer variantId,
            Integer quantity) {

        String sql = """
            INSERT INTO CartItems (CartId, VariantId, Quantity)
            OUTPUT
                INSERTED.CartItemId,
                INSERTED.CartId,
                INSERTED.VariantId,
                INSERTED.Quantity,
                INSERTED.CreatedAt,
                INSERTED.UpdatedAt
            VALUES (?, ?, ?)
            """;

        return jdbcTemplate.queryForObject(
            sql,
            cartItemRowMapper,
            cartId,
            variantId,
            quantity
        );
    }

    // Cập nhật số lượng sản phẩm
    public int updateQuantity(
            Integer cartItemId,
            Integer quantity) {

        String sql = """
            UPDATE CartItems
            SET Quantity = ?, UpdatedAt = SYSDATETIME()
            WHERE CartItemId = ?
            """;

        return jdbcTemplate.update(
            sql,
            quantity,
            cartItemId
        );
    }

    // Xóa sản phẩm khỏi giỏ hàng
    public int deleteItem(Integer cartItemId) {

        String sql = """
            DELETE FROM CartItems
            WHERE CartItemId = ?
            """;

        return jdbcTemplate.update(sql, cartItemId);
    }

    // Xóa toàn bộ sản phẩm trong giỏ hàng
    public int clearCart(Integer cartId) {

        String sql = """
            DELETE FROM CartItems
            WHERE CartId = ?
            """;

        return jdbcTemplate.update(sql, cartId);
    }
    // Tăng số lượng sản phẩm hiện có trong giỏ hàng
public int increaseQuantity(
        Integer cartItemId,
        Integer quantity) {

    String sql = """
        UPDATE CartItems
        SET Quantity = Quantity + ?,
            UpdatedAt = SYSDATETIME()
        WHERE CartItemId = ?
        """;

    return jdbcTemplate.update(
        sql,
        quantity,
        cartItemId
    );
}
// Lấy thông tin chi tiết sản phẩm trong giỏ hàng
public List<CartItemResponse> findCartDetailsByCartId(Integer cartId) {

    String sql = """
        SELECT
            ci.CartItemId,
            pv.VariantId,
            p.ProductId,
            p.ProductName,
            pv.SKU,
            pv.Size,
            p.ImageUrl,
            p.Price,
            ci.Quantity,
            (p.Price * ci.Quantity) AS Subtotal
        FROM CartItems ci
        INNER JOIN ProductVariants pv
            ON ci.VariantId = pv.VariantId
        INNER JOIN Products p
            ON pv.ProductId = p.ProductId
        WHERE ci.CartId = ?
        ORDER BY ci.CartItemId DESC
        """;

    return jdbcTemplate.query(sql, (rs, rowNum) -> {

        CartItemResponse response = new CartItemResponse();

        response.setCartItemId(rs.getInt("CartItemId"));
        response.setVariantId(rs.getInt("VariantId"));
        response.setProductId(rs.getInt("ProductId"));

        response.setProductName(rs.getString("ProductName"));
        response.setSku(rs.getString("SKU"));
        response.setSize(rs.getString("Size"));
        response.setImageUrl(rs.getString("ImageUrl"));

        response.setPrice(rs.getBigDecimal("Price"));
        response.setQuantity(rs.getInt("Quantity"));
        response.setSubtotal(rs.getBigDecimal("Subtotal"));

        return response;

    }, cartId);
}
}
