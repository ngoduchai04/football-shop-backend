
package football_shop_backend.service;

import football_shop_backend.dto.CreateOrderRequest;
import football_shop_backend.dto.CartItemResponse;
import football_shop_backend.dto.OrderDetailResponse;

import football_shop_backend.entity.Cart;
import football_shop_backend.entity.Order;
import football_shop_backend.entity.OrderItem;

import football_shop_backend.repository.CartRepository;
import football_shop_backend.repository.CartItemRepository;
import football_shop_backend.repository.OrderRepository;
import football_shop_backend.repository.OrderItemRepository;
import football_shop_backend.repository.ProductVariantRepository;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {

    private final CartService cartService;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductVariantRepository productVariantRepository;
    private final JdbcTemplate jdbcTemplate;

    public OrderService(
            CartService cartService,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductVariantRepository productVariantRepository,
            JdbcTemplate jdbcTemplate) {

        this.cartService = cartService;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productVariantRepository = productVariantRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    // ======================================
    // 1. LẤY ẢNH SẢN PHẨM THEO VARIANT ID
    // ======================================

    private String findProductImageByVariantId(
            Integer variantId) {

        if (variantId == null) {
            return null;
        }

        List<String> imageUrls = jdbcTemplate.query(
            """
            SELECT p.ImageUrl
            FROM dbo.ProductVariants AS pv
            INNER JOIN dbo.Products AS p
                ON p.ProductId = pv.ProductId
            WHERE pv.VariantId = ?
            """,
            (rs, rowNum) -> rs.getString("ImageUrl"),
            variantId
        );

        if (imageUrls.isEmpty()) {
            return null;
        }

        return imageUrls.get(0);
    }

    // ======================================
    // 2. TẠO ĐƠN HÀNG COD
    // ======================================

    @Transactional
    public Order createOrder(
            Integer userId,
            CreateOrderRequest request) {

        Cart cart = cartRepository
            .findByUserId(userId)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Giỏ hàng không tồn tại"
                )
            );

        List<CartItemResponse> cartItems =
            cartService.getCartItems(userId);

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException(
                "Giỏ hàng đang trống"
            );
        }

        BigDecimal totalAmount =
            BigDecimal.ZERO;

        for (CartItemResponse item : cartItems) {

            BigDecimal subtotal =
                item.getPrice().multiply(
                    BigDecimal.valueOf(
                        item.getQuantity()
                    )
                );

            totalAmount =
                totalAmount.add(subtotal);
        }

        String paymentMethod =
            request.getPaymentMethod();

        if (paymentMethod == null
                || paymentMethod.isBlank()) {
            paymentMethod = "COD";
        }

        if (!"COD".equals(paymentMethod)) {
            throw new IllegalArgumentException(
                "Hiện tại chỉ hỗ trợ COD"
            );
        }

        Order order = new Order();

        order.setUserId(userId);

        order.setOrderCode(
            "FS-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase()
        );

        order.setRecipientName(
            request.getRecipientName()
        );

        order.setPhone(
            request.getPhone()
        );

        order.setShippingAddress(
            request.getShippingAddress()
        );

        order.setNote(
            request.getNote()
        );

        order.setTotalAmount(
            totalAmount
        );

        order.setOrderStatus("PENDING");
        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus("UNPAID");

        order = orderRepository.save(order);

        // ==================================
        // LƯU CHI TIẾT VÀ TRỪ TỒN KHO
        // ==================================

        for (CartItemResponse cartItem : cartItems) {

            // Ảnh lấy từ sản phẩm tại thời điểm
            // tạo đơn hàng, không phụ thuộc
            // các thay đổi về sau.
            String imageUrl =
                findProductImageByVariantId(
                    cartItem.getVariantId()
                );

            boolean stockUpdated =
                productVariantRepository
                    .decreaseStock(
                        cartItem.getVariantId(),
                        cartItem.getQuantity()
                    );

            if (!stockUpdated) {
                throw new IllegalArgumentException(
                    "Sản phẩm "
                        + cartItem.getProductName()
                        + " không đủ tồn kho"
                );
            }

            OrderItem orderItem =
                new OrderItem();

            orderItem.setOrderId(
                order.getOrderId()
            );

            orderItem.setVariantId(
                cartItem.getVariantId()
            );

            orderItem.setProductName(
                cartItem.getProductName()
            );

            orderItem.setSku(
                cartItem.getSku()
            );

            orderItem.setSize(
                cartItem.getSize()
            );

            // LƯU ẢNH SNAPSHOT
            orderItem.setImageUrl(
                imageUrl
            );

            orderItem.setUnitPrice(
                cartItem.getPrice()
            );

            orderItem.setQuantity(
                cartItem.getQuantity()
            );

            BigDecimal subtotal =
                cartItem.getPrice().multiply(
                    BigDecimal.valueOf(
                        cartItem.getQuantity()
                    )
                );

            orderItem.setSubtotal(subtotal);

            orderItemRepository.save(
                orderItem
            );
        }

        // Xóa giỏ sau khi lưu đơn thành công.
        cartItemRepository.clearCart(
            cart.getCartId()
        );

        return order;
    }

    // ======================================
    // 3. LẤY LỊCH SỬ ĐƠN CHƯA BỊ ẨN
    // ======================================

    public List<Order> getOrderHistory(
            Integer userId) {

        List<Order> orders =
            orderRepository.findByUserId(userId);

        List<Integer> visibleIds =
            jdbcTemplate.queryForList(
                """
                SELECT OrderId
                FROM dbo.Orders
                WHERE UserId = ?
                  AND IsHiddenByCustomer = 0
                """,
                Integer.class,
                userId
            );

        Set<Integer> visibleIdSet =
            new HashSet<>(visibleIds);

        return orders.stream()
            .filter(order ->
                visibleIdSet.contains(
                    order.getOrderId()
                )
            )
            .toList();
    }

    // ======================================
    // 4. XEM CHI TIẾT ĐƠN HÀNG
    // ======================================

    public OrderDetailResponse getOrderDetail(
            Integer userId,
            Integer orderId) {

        Order order =
            orderRepository.findById(orderId);

        if (order == null) {
            throw new ResourceNotFoundException(
                "Đơn hàng không tồn tại"
            );
        }

        if (!Objects.equals(
                order.getUserId(),
                userId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Không tìm thấy đơn hàng"
            );
        }

        List<OrderItem> items =
            orderItemRepository.findByOrderId(
                orderId
            );

        return new OrderDetailResponse(
            order,
            items
        );
    }

    // ======================================
    // 5. KHÓA ĐƠN HÀNG KHI CẬP NHẬT
    // ======================================

    private record LockedOrder(
        Integer userId,
        String status
    ) {}

    private LockedOrder lockOrder(
            Integer orderId) {

        List<LockedOrder> results =
            jdbcTemplate.query(
                """
                SELECT UserId, OrderStatus
                FROM dbo.Orders WITH (UPDLOCK, HOLDLOCK)
                WHERE OrderId = ?
                """,
                (rs, rowNum) ->
                    new LockedOrder(
                        rs.getInt("UserId"),
                        rs.getString("OrderStatus")
                    ),
                orderId
            );

        if (results.isEmpty()) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Đơn hàng không tồn tại"
            );
        }

        return results.get(0);
    }

    // ======================================
    // 6. HOÀN TỒN KHO KHI HỦY ĐƠN
    // ======================================

    private void restoreStockForOrder(
            Integer orderId) {

        List<OrderItem> items =
            orderItemRepository.findByOrderId(
                orderId
            );

        for (OrderItem item : items) {

            Integer variantId =
                item.getVariantId();

            // Lịch sử áo đấu cũ đã mất biến thể.
            if (variantId == null) {
                continue;
            }

            int quantity =
                item.getQuantity();

            if (quantity <= 0) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Số lượng trong đơn không hợp lệ"
                );
            }

            int rowsUpdated =
                jdbcTemplate.update(
                    """
                    UPDATE dbo.ProductVariants
                    SET StockQuantity =
                        StockQuantity + ?
                    WHERE VariantId = ?
                    """,
                    quantity,
                    variantId
                );

            if (rowsUpdated != 1) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Không thể hoàn tồn kho"
                );
            }
        }
    }

    // ======================================
    // 7. KHÁCH HÀNG HỦY ĐƠN
    // ======================================

    @Transactional
    public void cancelOrder(
            Integer userId,
            Integer orderId) {

        LockedOrder locked =
            lockOrder(orderId);

        if (!Objects.equals(
                locked.userId(),
                userId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Không tìm thấy đơn hàng"
            );
        }

        if (!"PENDING".equalsIgnoreCase(
                locked.status())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Chỉ có thể hủy đơn chờ xác nhận"
            );
        }

        int rowsUpdated =
            jdbcTemplate.update(
                """
                UPDATE dbo.Orders
                SET OrderStatus = 'CANCELLED',
                    UpdatedAt = SYSDATETIME()
                WHERE OrderId = ?
                  AND UserId = ?
                  AND OrderStatus = 'PENDING'
                """,
                orderId,
                userId
            );

        if (rowsUpdated != 1) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Trạng thái đơn đã thay đổi"
            );
        }

        restoreStockForOrder(orderId);
    }

    // ======================================
    // 8. ẨN ĐƠN KHỎI LỊCH SỬ KHÁCH
    // ======================================

    @Transactional
    public void hideOrder(
            Integer userId,
            Integer orderId) {

        LockedOrder locked =
            lockOrder(orderId);

        if (!Objects.equals(
                locked.userId(),
                userId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Không tìm thấy đơn hàng"
            );
        }

        String status =
            locked.status();

        boolean canHide =
            "CANCELLED".equalsIgnoreCase(status)
            || "COMPLETED".equalsIgnoreCase(status)
            || "DELIVERED".equalsIgnoreCase(status);

        if (!canHide) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Chỉ có thể ẩn đơn đã kết thúc"
            );
        }

        int rowsUpdated =
            jdbcTemplate.update(
                """
                UPDATE dbo.Orders
                SET IsHiddenByCustomer = 1,
                    UpdatedAt = SYSDATETIME()
                WHERE OrderId = ?
                  AND UserId = ?
                  AND IsHiddenByCustomer = 0
                """,
                orderId,
                userId
            );

        if (rowsUpdated != 1) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Đơn đã được ẩn"
            );
        }
    }

    // ======================================
    // 9. ADMIN: XEM TẤT CẢ ĐƠN
    // ======================================

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // ======================================
    // 10. ADMIN: XEM CHI TIẾT ĐƠN
    // ======================================

    public OrderDetailResponse getAdminOrderDetail(
            Integer orderId) {

        Order order =
            orderRepository.findById(orderId);

        if (order == null) {
            throw new ResourceNotFoundException(
                "Đơn hàng không tồn tại"
            );
        }

        List<OrderItem> items =
            orderItemRepository.findByOrderId(
                orderId
            );

        return new OrderDetailResponse(
            order,
            items
        );
    }

    // ======================================
    // 11. ADMIN: CẬP NHẬT TRẠNG THÁI
    // ======================================

    @Transactional
    public void updateOrderStatus(
            Integer orderId,
            String status) {

        if (status == null || status.isBlank()) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Trạng thái không hợp lệ"
            );
        }

        String normalizedStatus =
            status.trim().toUpperCase();

        Set<String> validStatuses =
            Set.of(
                "PENDING",
                "CONFIRMED",
                "SHIPPING",
                "COMPLETED",
                "CANCELLED"
            );

        if (!validStatuses.contains(
                normalizedStatus)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Trạng thái không hợp lệ"
            );
        }

        LockedOrder locked =
            lockOrder(orderId);

        String currentStatus =
            locked.status();

        if (normalizedStatus.equalsIgnoreCase(
                currentStatus)) {
            return;
        }

        if ("CANCELLED".equalsIgnoreCase(
                currentStatus)
                || "COMPLETED".equalsIgnoreCase(
                    currentStatus)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Không thể thay đổi đơn đã kết thúc"
            );
        }

        if ("PENDING".equals(normalizedStatus)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Không thể đưa đơn về chờ xác nhận"
            );
        }

        if ("CANCELLED".equals(normalizedStatus)) {

            boolean canCancel =
                "PENDING".equalsIgnoreCase(
                    currentStatus)
                || "CONFIRMED".equalsIgnoreCase(
                    currentStatus);

            if (!canCancel) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Không thể hủy đơn đang giao"
                );
            }
        }

        int rowsUpdated =
            jdbcTemplate.update(
                """
                UPDATE dbo.Orders
                SET OrderStatus = ?,
                    UpdatedAt = SYSDATETIME()
                WHERE OrderId = ?
                  AND OrderStatus = ?
                """,
                normalizedStatus,
                orderId,
                currentStatus
            );

        if (rowsUpdated != 1) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Trạng thái đơn đã thay đổi"
            );
        }

        if ("CANCELLED".equals(
                normalizedStatus)) {
            restoreStockForOrder(orderId);
        }
    }
}
