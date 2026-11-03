
package football_shop_backend.controller;

import football_shop_backend.dto.CreateOrderRequest;
import football_shop_backend.dto.OrderDetailResponse;
import football_shop_backend.entity.Order;
import football_shop_backend.entity.User;
import football_shop_backend.repository.UserRepository;
import football_shop_backend.service.OrderService;

import jakarta.validation.Valid;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;
    private final UserRepository userRepository;

    public OrderController(
            OrderService orderService,
            UserRepository userRepository) {

        this.orderService = orderService;
        this.userRepository = userRepository;
    }

    // ======================================
    // 1. LẤY USER TỪ JWT
    // ======================================

    private User getAuthenticatedUser(
            Authentication authentication) {

        if (authentication == null
                || !authentication.isAuthenticated()) {
            throw new org.springframework.web.server
                .ResponseStatusException(
                    org.springframework.http.HttpStatus.UNAUTHORIZED,
                    "Bạn cần đăng nhập"
                );
        }

        return userRepository
            .findByEmail(authentication.getName())
            .orElseThrow(() ->
                new org.springframework.web.server
                    .ResponseStatusException(
                        org.springframework.http.HttpStatus.UNAUTHORIZED,
                        "Không tìm thấy tài khoản"
                    )
            );
    }

    // ======================================
    // 2. TẠO ĐƠN HÀNG
    // ======================================

    @PostMapping
    public ResponseEntity<Order> createOrder(
            Authentication authentication,
            @Valid @RequestBody CreateOrderRequest request) {

        User user = getAuthenticatedUser(authentication);

        Order order = orderService.createOrder(
            user.getUserId(),
            request
        );

        return ResponseEntity
            .created(
                URI.create(
                    "/api/orders/" + order.getOrderId()
                )
            )
            .body(order);
    }

    // ======================================
    // 3. LỊCH SỬ ĐƠN HÀNG
    // ======================================

    @GetMapping
    public ResponseEntity<List<Order>> getOrderHistory(
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        return ResponseEntity.ok(
            orderService.getOrderHistory(
                user.getUserId()
            )
        );
    }

    // ======================================
    // 4. XEM CHI TIẾT ĐƠN HÀNG
    // ======================================

    @GetMapping("/{orderId}")
    public ResponseEntity<OrderDetailResponse> getOrderDetail(
            Authentication authentication,
            @PathVariable Integer orderId) {

        User user = getAuthenticatedUser(authentication);

        return ResponseEntity.ok(
            orderService.getOrderDetail(
                user.getUserId(),
                orderId
            )
        );
    }

    // ======================================
    // 5. KHÁCH HÀNG HỦY ĐƠN
    // ======================================

    @PatchMapping("/{orderId}/cancel")
    public ResponseEntity<Map<String, String>> cancelOrder(
            Authentication authentication,
            @PathVariable Integer orderId) {

        User user = getAuthenticatedUser(authentication);

        orderService.cancelOrder(
            user.getUserId(),
            orderId
        );

        return ResponseEntity.ok(
            Map.of(
                "message", "Đã hủy đơn hàng thành công",
                "orderStatus", "CANCELLED"
            )
        );
    }

    // ======================================
    // 6. ẨN ĐƠN KHỎI LỊCH SỬ
    // ======================================

    @PatchMapping("/{orderId}/hide")
    public ResponseEntity<Map<String, String>> hideOrder(
            Authentication authentication,
            @PathVariable Integer orderId) {

        User user = getAuthenticatedUser(authentication);

        orderService.hideOrder(
            user.getUserId(),
            orderId
        );

        return ResponseEntity.ok(
            Map.of(
                "message", "Đã ẩn đơn hàng khỏi lịch sử"
            )
        );
    }
}
