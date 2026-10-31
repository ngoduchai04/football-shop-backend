
package football_shop_backend.service;

import football_shop_backend.entity.Cart;
import football_shop_backend.entity.CartItem;
import football_shop_backend.repository.CartItemRepository;
import football_shop_backend.repository.CartRepository;
import football_shop_backend.dto.CartResponse;
import java.math.BigDecimal;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import football_shop_backend.dto.CartItemResponse;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final JdbcTemplate jdbcTemplate;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            JdbcTemplate jdbcTemplate) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    // Lấy giỏ hàng, nếu chưa có thì tạo mới
    @Transactional
    public Cart getOrCreateCart(Integer userId) {

        return cartRepository.findByUserId(userId)
            .orElseGet(() -> cartRepository.createCart(userId));
    }

    // Lấy thông tin chi tiết sản phẩm trong giỏ hàng
    public List<CartItemResponse> getCartItems(Integer userId) {

        Cart cart = getOrCreateCart(userId);

        return cartItemRepository.findCartDetailsByCartId(
            cart.getCartId()
        );
    }

    // Lấy toàn bộ giỏ hàng và tính tổng tiền
    public CartResponse getCart(Integer userId) {

        List<CartItemResponse> items = getCartItems(userId);

        int totalQuantity = 0;
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItemResponse item : items) {

            totalQuantity += item.getQuantity();

            totalAmount = totalAmount.add(
                item.getSubtotal()
            );
        }

        return new CartResponse(
            items,
            totalQuantity,
            totalAmount
        );
    }

    // Thêm sản phẩm vào giỏ hàng
    @Transactional
    public CartItem addItem(
            Integer userId,
            Integer variantId,
            Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                "Số lượng phải lớn hơn 0"
            );
        }

        String stockSql = """
            SELECT StockQuantity
            FROM ProductVariants
            WHERE VariantId = ?
            """;

        List<Integer> stockResults = jdbcTemplate.query(
            stockSql,
            (rs, rowNum) -> rs.getInt("StockQuantity"),
            variantId
        );

        if (stockResults.isEmpty()) {
            throw new ResourceNotFoundException(
                "Biến thể sản phẩm không tồn tại"
            );
        }

        int stockQuantity = stockResults.get(0);

        Cart cart = getOrCreateCart(userId);

        CartItem existingItem =
            cartItemRepository.findByCartIdAndVariantId(
                cart.getCartId(),
                variantId
            );

        int currentQuantity = existingItem == null
            ? 0
            : existingItem.getQuantity();

        if (currentQuantity + quantity > stockQuantity) {
            throw new IllegalArgumentException(
                "Số lượng vượt quá tồn kho. Tồn kho hiện tại: "
                    + stockQuantity
            );
        }

        if (existingItem != null) {

            cartItemRepository.increaseQuantity(
                existingItem.getCartItemId(),
                quantity
            );

            existingItem.setQuantity(
                currentQuantity + quantity
            );

            return existingItem;
        }

        return cartItemRepository.addItem(
            cart.getCartId(),
            variantId,
            quantity
        );
    }

    // Cập nhật số lượng sản phẩm trong giỏ hàng
    @Transactional
    public CartItem updateItem(
            Integer userId,
            Integer cartItemId,
            Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException(
                "Số lượng phải lớn hơn 0"
            );
        }

        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Giỏ hàng không tồn tại"
                )
            );

        CartItem item = cartItemRepository
            .findByCartIdAndItemId(
                cart.getCartId(),
                cartItemId
            );

        if (item == null) {
            throw new ResourceNotFoundException(
                "Sản phẩm không tồn tại trong giỏ hàng"
            );
        }

        Integer stockQuantity = jdbcTemplate.queryForObject(
            """
            SELECT StockQuantity
            FROM ProductVariants
            WHERE VariantId = ?
            """,
            Integer.class,
            item.getVariantId()
        );

        if (stockQuantity == null || quantity > stockQuantity) {
            throw new IllegalArgumentException(
                "Số lượng vượt quá tồn kho"
            );
        }

        cartItemRepository.updateQuantity(
            cartItemId,
            quantity
        );

        item.setQuantity(quantity);

        return item;
    }

    // Xóa sản phẩm khỏi giỏ hàng
    @Transactional
    public void removeItem(
            Integer userId,
            Integer cartItemId) {

        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Giỏ hàng không tồn tại"
                )
            );

        CartItem item = cartItemRepository
            .findByCartIdAndItemId(
                cart.getCartId(),
                cartItemId
            );

        if (item == null) {
            throw new ResourceNotFoundException(
                "Sản phẩm không tồn tại trong giỏ hàng"
            );
        }

        cartItemRepository.deleteItem(cartItemId);
    }
}
