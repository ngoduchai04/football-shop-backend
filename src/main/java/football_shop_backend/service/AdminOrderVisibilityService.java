
package football_shop_backend.service;

import football_shop_backend.entity.Order;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AdminOrderVisibilityService {

    private final JdbcTemplate jdbcTemplate;

    public AdminOrderVisibilityService(
            JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // =====================================
    // 1. LỌC DANH SÁCH ĐƠN HÀNG
    // =====================================

    public List<Order> filterOrders(
            List<Order> allOrders,
            String view) {

        String mode = view == null
            ? "all"
            : view.trim().toLowerCase();

        // Mặc định giữ tất cả đơn để
        // Dashboard hiện tại không bị ảnh hưởng.
        if ("all".equals(mode)) {
            return allOrders;
        }

        if (!"visible".equals(mode)
                && !"hidden".equals(mode)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Bộ lọc danh sách không hợp lệ"
            );
        }

        int hiddenValue = "hidden".equals(mode)
            ? 1
            : 0;

        List<Integer> ids = jdbcTemplate.queryForList(
            """
            SELECT OrderId
            FROM dbo.Orders
            WHERE IsHiddenByAdmin = ?
            """,
            Integer.class,
            hiddenValue
        );

        Set<Integer> matchingIds = new HashSet<>(ids);

        return allOrders.stream()
            .filter(order ->
                matchingIds.contains(order.getOrderId())
            )
            .toList();
    }

    // =====================================
    // 2. ADMIN ẨN ĐƠN HÀNG
    // =====================================

    @Transactional
    public void hideOrder(Integer orderId) {

        // Chỉ ẩn đơn đã kết thúc.
        // Không ảnh hưởng OrderStatus hay tồn kho.
        int affectedRows = jdbcTemplate.update(
            """
            UPDATE dbo.Orders
            SET IsHiddenByAdmin = 1,
                UpdatedAt = SYSDATETIME()
            WHERE OrderId = ?
              AND IsHiddenByAdmin = 0
              AND OrderStatus IN (
                  'CANCELLED',
                  'COMPLETED',
                  'DELIVERED'
              )
            """,
            orderId
        );

        if (affectedRows != 1) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Đơn không thể ẩn, đã ẩn hoặc không còn hợp lệ"
            );
        }
    }

    // =====================================
    // 3. ADMIN KHÔI PHỤC ĐƠN HÀNG
    // =====================================

    @Transactional
    public void restoreOrder(Integer orderId) {

        int affectedRows = jdbcTemplate.update(
            """
            UPDATE dbo.Orders
            SET IsHiddenByAdmin = 0,
                UpdatedAt = SYSDATETIME()
            WHERE OrderId = ?
              AND IsHiddenByAdmin = 1
            """,
            orderId
        );

        if (affectedRows != 1) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Đơn chưa được ẩn hoặc không tồn tại"
            );
        }
    }
}
