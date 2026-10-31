
package football_shop_backend.repository;

import football_shop_backend.entity.Order;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.jdbc.core.SqlParameter;
import java.sql.Types;

import java.util.List;

@Repository
public class OrderRepository {

    private final JdbcTemplate jdbcTemplate;

    public OrderRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Order> orderRowMapper = (rs, rowNum) -> {
        Order order = new Order();

        order.setOrderId(rs.getInt("OrderId"));
        order.setUserId(rs.getInt("UserId"));
        order.setOrderCode(rs.getString("OrderCode"));

        order.setRecipientName(rs.getString("RecipientName"));
        order.setPhone(rs.getString("Phone"));
        order.setShippingAddress(rs.getString("ShippingAddress"));
        order.setNote(rs.getString("Note"));

        order.setTotalAmount(rs.getBigDecimal("TotalAmount"));
        order.setOrderStatus(rs.getString("OrderStatus"));
        order.setPaymentMethod(rs.getString("PaymentMethod"));
        order.setPaymentStatus(rs.getString("PaymentStatus"));

        order.setCreatedAt(rs.getTimestamp("CreatedAt").toLocalDateTime());

        if (rs.getTimestamp("UpdatedAt") != null) {
            order.setUpdatedAt(
                rs.getTimestamp("UpdatedAt").toLocalDateTime()
            );
        }

        return order;
    };

    // Lấy danh sách đơn hàng của một người dùng
    public List<Order> findByUserId(Integer userId) {

        String sql = """
            SELECT *
            FROM Orders
            WHERE UserId = ?
            ORDER BY CreatedAt DESC
            """;

        return jdbcTemplate.query(sql, orderRowMapper, userId);
    }
    // ADMIN: Lấy tất cả đơn hàng
public List<Order> findAll() {

    String sql = """
        SELECT *
        FROM Orders
        ORDER BY CreatedAt DESC
        """;

    return jdbcTemplate.query(sql, orderRowMapper);
}

    // Tìm đơn hàng theo OrderId
    public Order findById(Integer orderId) {

        String sql = """
            SELECT *
            FROM Orders
            WHERE OrderId = ?
            """;

        List<Order> orders = jdbcTemplate.query(
            sql, orderRowMapper, orderId
        );

        return orders.isEmpty() ? null : orders.get(0);
    }

    // Tìm đơn hàng theo mã đơn hàng
    public Order findByOrderCode(String orderCode) {

        String sql = """
            SELECT *
            FROM Orders
            WHERE OrderCode = ?
            """;

        List<Order> orders = jdbcTemplate.query(
            sql, orderRowMapper, orderCode
        );

        return orders.isEmpty() ? null : orders.get(0);
    }
    
    // Tạo đơn hàng mới
    public Order save(Order order) {

        String sql = """
            INSERT INTO Orders (
                UserId,
                OrderCode,
                RecipientName,
                Phone,
                ShippingAddress,
                Note,
                TotalAmount,
                OrderStatus,
                PaymentMethod,
                PaymentStatus
            )
            OUTPUT INSERTED.OrderId
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        Integer orderId = jdbcTemplate.queryForObject(
            sql,
            Integer.class,
            order.getUserId(),
            order.getOrderCode(),
            order.getRecipientName(),
            order.getPhone(),
            order.getShippingAddress(),
            order.getNote(),
            order.getTotalAmount(),
            order.getOrderStatus(),
            order.getPaymentMethod(),
            order.getPaymentStatus()
        );

        order.setOrderId(orderId);

        return order;
    }
    public boolean updateOrderStatus(Integer orderId, String status) {

    String sql = """
        UPDATE Orders
        SET OrderStatus = ?,
            UpdatedAt = SYSDATETIME()
        WHERE OrderId = ?
        """;

    int rowsAffected = jdbcTemplate.update(
        sql,
        status,
        orderId
    );

    return rowsAffected > 0;
}

}
