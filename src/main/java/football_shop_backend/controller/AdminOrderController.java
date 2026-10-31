package football_shop_backend.controller;

import football_shop_backend.entity.Order;
import football_shop_backend.service.OrderService;
import football_shop_backend.dto.UpdateOrderStatusRequest;
import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // ADMIN: Xem tất cả đơn hàng
    @GetMapping
    public ResponseEntity<List<Order>> getAllOrders() {

        List<Order> orders = orderService.getAllOrders();

        return ResponseEntity.ok(orders);
    }
    @GetMapping("/{orderId}")
public ResponseEntity<?> getOrderDetail(
        @PathVariable Integer orderId) {

    return ResponseEntity.ok(
        orderService.getAdminOrderDetail(orderId)
    );
}
@PutMapping("/{orderId}/status")
public ResponseEntity<?> updateOrderStatus(
        @PathVariable Integer orderId,
        @Valid @RequestBody UpdateOrderStatusRequest request) {

    orderService.updateOrderStatus(
        orderId,
        request.getStatus()
    );

    return ResponseEntity.ok(
        "Cập nhật trạng thái đơn hàng thành công"
    );
}
}