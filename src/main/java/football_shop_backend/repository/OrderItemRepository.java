
package football_shop_backend.repository;

import football_shop_backend.entity.OrderItem;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class OrderItemRepository {

    private final JdbcTemplate jdbcTemplate;

    public OrderItemRepository(
            JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // ======================================
    // ÁNH XẠ ROW SQL -> ORDER ITEM
    // ======================================

    private final RowMapper<OrderItem> orderItemRowMapper =
        (rs, rowNum) -> {

            OrderItem item = new OrderItem();

            item.setOrderItemId(
                rs.getInt("OrderItemId")
            );

            item.setOrderId(
                rs.getInt("OrderId")
            );

            int variantId = rs.getInt("VariantId");

            item.setVariantId(
                rs.wasNull() ? null : variantId
            );

            item.setProductName(
                rs.getString("ProductName")
            );

            item.setSku(
                rs.getString("SKU")
            );

            item.setSize(
                rs.getString("Size")
            );

            // Ảnh đã lưu tại thời điểm mua hàng
            item.setImageUrl(
                rs.getString("ImageUrl")
            );

            item.setUnitPrice(
                rs.getBigDecimal("UnitPrice")
            );

            item.setQuantity(
                rs.getInt("Quantity")
            );

            item.setSubtotal(
                rs.getBigDecimal("Subtotal")
            );

            return item;
        };

    // ======================================
    // LẤY SẢN PHẨM TRONG MỘT ĐƠN HÀNG
    // ======================================

    public List<OrderItem> findByOrderId(
            Integer orderId) {

        String sql = """
            SELECT
                OrderItemId,
                OrderId,
                VariantId,
                ProductName,
                SKU,
                Size,
                ImageUrl,
                UnitPrice,
                Quantity,
                Subtotal
            FROM dbo.OrderItems
            WHERE OrderId = ?
            ORDER BY OrderItemId ASC
            """;

        return jdbcTemplate.query(
            sql,
            orderItemRowMapper,
            orderId
        );
    }

    // ======================================
    // LƯU SẢN PHẨM VÀ ẢNH VÀO ĐƠN HÀNG
    // ======================================

    public OrderItem save(OrderItem item) {

        String sql = """
            INSERT INTO dbo.OrderItems (
                OrderId,
                VariantId,
                ProductName,
                SKU,
                Size,
                ImageUrl,
                UnitPrice,
                Quantity,
                Subtotal
            )
            OUTPUT INSERTED.OrderItemId
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        Integer orderItemId =
            jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                item.getOrderId(),
                item.getVariantId(),
                item.getProductName(),
                item.getSku(),
                item.getSize(),
                item.getImageUrl(),
                item.getUnitPrice(),
                item.getQuantity(),
                item.getSubtotal()
            );

        item.setOrderItemId(orderItemId);

        return item;
    }
}
