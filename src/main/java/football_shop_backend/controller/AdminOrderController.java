
package football_shop_backend.controller;

import football_shop_backend.entity.Order;
import football_shop_backend.service.OrderService;
import football_shop_backend.service.AdminOrderVisibilityService;
import football_shop_backend.dto.UpdateOrderStatusRequest;

import jakarta.validation.Valid;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;
    private final AdminOrderVisibilityService visibilityService;

    public AdminOrderController(
            OrderService orderService,
            AdminOrderVisibilityService visibilityService) {

        this.orderService = orderService;
        this.visibilityService = visibilityService;
    }

    // =====================================
    // 1. LẤY DANH SÁCH ĐƠN HÀNG
    // =====================================

    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders(
            @RequestParam(defaultValue = "all")
            String view) {

        List<Order> allOrders =
            orderService.getAllOrders();

        List<Order> filtered =
            visibilityService.filterOrders(
                allOrders,
                view
            );

        return ResponseEntity.ok(filtered);
    }

    // =====================================
    // 2. XEM CHI TIẾT ĐƠN HÀNG
    // =====================================

    @GetMapping("/{orderId}")
    public ResponseEntity<?> getOrderDetail(
            @PathVariable Integer orderId) {

        return ResponseEntity.ok(
            orderService.getAdminOrderDetail(
                orderId
            )
        );
    }

    // =====================================
    // 3. CẬP NHẬT TRẠNG THÁI ĐƠN
    // =====================================

    @PutMapping("/{orderId}/status")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable Integer orderId,
            @Valid @RequestBody
            UpdateOrderStatusRequest request) {

        orderService.updateOrderStatus(
            orderId,
            request.getStatus()
        );

        return ResponseEntity.ok(
            "Cập nhật trạng thái đơn hàng thành công"
        );
    }

    // =====================================
    // 4. ADMIN ẨN ĐƠN
    // =====================================

    @PatchMapping("/{orderId}/hide")
    public ResponseEntity<Map<String, String>> hideOrder(
            @PathVariable Integer orderId) {

        visibilityService.hideOrder(orderId);

        return ResponseEntity.ok(
            Map.of(
                "message",
                "Đã ẩn đơn hàng khỏi danh sách quản trị"
            )
        );
    }

    // =====================================
    // 5. ADMIN KHÔI PHỤC ĐƠN
    // =====================================

    @PatchMapping("/{orderId}/restore")
    public ResponseEntity<Map<String, String>> restoreOrder(
            @PathVariable Integer orderId) {

        visibilityService.restoreOrder(orderId);

        return ResponseEntity.ok(
            Map.of(
                "message",
                "Đã khôi phục đơn hàng"
            )
        );
    }
}
