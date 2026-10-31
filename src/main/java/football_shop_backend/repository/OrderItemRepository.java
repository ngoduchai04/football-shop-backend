
package football_shop_backend.repository;

import football_shop_backend.entity.OrderItem;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderItemRepository {

    private final JdbcTemplate jdbcTemplate;

    public OrderItemRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<OrderItem> orderItemRowMapper = (rs, rowNum) -> {
        OrderItem item = new OrderItem();

        item.setOrderItemId(rs.getInt("OrderItemId"));
        item.setOrderId(rs.getInt("OrderId"));

        int variantId = rs.getInt("VariantId");
        item.setVariantId(rs.wasNull() ? null : variantId);

        item.setProductName(rs.getString("ProductName"));
        item.setSku(rs.getString("SKU"));
        item.setSize(rs.getString("Size"));

        item.setUnitPrice(rs.getBigDecimal("UnitPrice"));
        item.setQuantity(rs.getInt("Quantity"));
        item.setSubtotal(rs.getBigDecimal("Subtotal"));

        return item;
    };

    // Lấy danh sách sản phẩm trong một đơn hàng
    public List<OrderItem> findByOrderId(Integer orderId) {

        String sql = """
            SELECT *
            FROM OrderItems
            WHERE OrderId = ?
            ORDER BY OrderItemId ASC
            """;

        return jdbcTemplate.query(
            sql,
            orderItemRowMapper,
            orderId
        );
    }

    // Thêm sản phẩm vào đơn hàng
    public OrderItem save(OrderItem item) {

        String sql = """
            INSERT INTO OrderItems (
                OrderId,
                VariantId,
                ProductName,
                SKU,
                Size,
                UnitPrice,
                Quantity,
                Subtotal
            )
            OUTPUT INSERTED.OrderItemId
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;

        Integer orderItemId = jdbcTemplate.queryForObject(
            sql,
            Integer.class,
            item.getOrderId(),
            item.getVariantId(),
            item.getProductName(),
            item.getSku(),
            item.getSize(),
            item.getUnitPrice(),
            item.getQuantity(),
            item.getSubtotal()
        );

        item.setOrderItemId(orderItemId);

        return item;
    }
}
