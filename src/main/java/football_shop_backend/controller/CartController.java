package football_shop_backend.controller;

import football_shop_backend.dto.AddCartItemRequest;
import football_shop_backend.entity.CartItem;
import football_shop_backend.entity.User;
import football_shop_backend.repository.UserRepository;
import football_shop_backend.service.CartService;
import football_shop_backend.dto.CartItemResponse;
import football_shop_backend.dto.CartResponse;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;
    private final UserRepository userRepository;

    public CartController(
            CartService cartService,
            UserRepository userRepository) {
        this.cartService = cartService;
        this.userRepository = userRepository;
    }

    // Lấy toàn bộ giỏ hàng của tài khoản đang đăng nhập
@GetMapping
public ResponseEntity<CartResponse> getCart(
        Authentication authentication) {

    User user = getAuthenticatedUser(authentication);

    CartResponse cart = cartService.getCart(
        user.getUserId()
    );

    return ResponseEntity.ok(cart);
}

    // Thêm sản phẩm vào giỏ hàng
    @PostMapping("/items")
    public ResponseEntity<CartItem> addItem(
            Authentication authentication,
            @Valid @RequestBody AddCartItemRequest request) {

        User user = getAuthenticatedUser(authentication);

        CartItem item = cartService.addItem(
                user.getUserId(),
                request.getVariantId(),
                request.getQuantity()
        );

        return ResponseEntity.ok(item);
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
    // Cập nhật số lượng sản phẩm trong giỏ hàng
@PutMapping("/items/{cartItemId}")
public ResponseEntity<CartItem> updateItem(
        Authentication authentication,
        @PathVariable Integer cartItemId,
        @Valid @RequestBody AddCartItemRequest request) {

    User user = getAuthenticatedUser(authentication);

    CartItem item = cartService.updateItem(
        user.getUserId(),
        cartItemId,
        request.getQuantity()
    );

    return ResponseEntity.ok(item);
}

// Xóa sản phẩm khỏi giỏ hàng
@DeleteMapping("/items/{cartItemId}")
public ResponseEntity<Void> removeItem(
        Authentication authentication,
        @PathVariable Integer cartItemId) {

    User user = getAuthenticatedUser(authentication);

    cartService.removeItem(
        user.getUserId(),
        cartItemId
    );

    return ResponseEntity.noContent().build();
}
}