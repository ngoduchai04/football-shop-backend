
package football_shop_backend.controller;

import football_shop_backend.dto.CreateOrderRequest;
import football_shop_backend.entity.Order;
import football_shop_backend.entity.User;
import football_shop_backend.repository.UserRepository;
import football_shop_backend.service.OrderService;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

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

    // Tạo đơn hàng từ giỏ hàng của người dùng đang đăng nhập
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
            .created(URI.create("/api/orders/" + order.getOrderId()))
            .body(order);
    }

    // Xác định tài khoản từ JWT đang đăng nhập
    private User getAuthenticatedUser(Authentication authentication) {

        return userRepository.findByEmail(authentication.getName())
            .orElseThrow(() ->
                new IllegalArgumentException(
                    "Không tìm thấy tài khoản"
                )
            );
    }

    // Xem lịch sử đơn hàng của tài khoản đang đăng nhập
    @GetMapping
    public ResponseEntity<List<Order>> getOrderHistory(
            Authentication authentication) {

        User user = getAuthenticatedUser(authentication);

        List<Order> orders = orderService.getOrderHistory(
            user.getUserId()
        );

        return ResponseEntity.ok(orders);
    }

    // Xem chi tiết một đơn hàng
    @GetMapping("/{orderId}")
    public ResponseEntity<football_shop_backend.dto.OrderDetailResponse>
            getOrderDetail(
                    Authentication authentication,
                    @PathVariable Integer orderId) {

        User user = getAuthenticatedUser(authentication);

        var orderDetail = orderService.getOrderDetail(
            user.getUserId(),
            orderId
        );

        return ResponseEntity.ok(orderDetail);
    }

}
