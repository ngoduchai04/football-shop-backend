
package football_shop_backend.service;

import football_shop_backend.dto.CreateOrderRequest;
import football_shop_backend.dto.CartItemResponse;
import football_shop_backend.entity.Cart;
import football_shop_backend.entity.Order;
import football_shop_backend.entity.OrderItem;
import football_shop_backend.repository.CartRepository;
import football_shop_backend.repository.CartItemRepository;
import football_shop_backend.repository.OrderRepository;
import football_shop_backend.repository.OrderItemRepository;
import football_shop_backend.repository.ProductVariantRepository;
import football_shop_backend.dto.OrderDetailResponse;


import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final CartService cartService;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductVariantRepository productVariantRepository;

    public OrderService(
            CartService cartService,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            ProductVariantRepository productVariantRepository) {

        this.cartService = cartService;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.productVariantRepository = productVariantRepository;
    }

    // Tạo đơn hàng từ giỏ hàng
    @Transactional
    public Order createOrder(
            Integer userId,
            CreateOrderRequest request) {

        // 1. Lấy giỏ hàng của người dùng
        Cart cart = cartRepository.findByUserId(userId)
    .orElseThrow(() ->
        new ResourceNotFoundException("Giỏ hàng không tồn tại")
    );
        // 2. Lấy danh sách sản phẩm trong giỏ hàng
        List<CartItemResponse> cartItems =
            cartService.getCartItems(userId);

        if (cartItems.isEmpty()) {
            throw new IllegalArgumentException(
                "Giỏ hàng đang trống"
            );
        }

        // 3. Tính tổng tiền đơn hàng
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItemResponse item : cartItems) {
            BigDecimal subtotal = item.getPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));

            totalAmount = totalAmount.add(subtotal);
        }

        // 4. Kiểm tra phương thức thanh toán
        String paymentMethod = request.getPaymentMethod();

        if (paymentMethod == null || paymentMethod.isBlank()) {
            paymentMethod = "COD";
        }

        if (!paymentMethod.equals("COD")) {
            throw new IllegalArgumentException(
                "Hiện tại chỉ hỗ trợ thanh toán khi nhận hàng (COD)"
            );
        }

        // 5. Tạo thông tin đơn hàng
        Order order = new Order();

        order.setUserId(userId);
        order.setOrderCode(
            "FS-" + UUID.randomUUID().toString()
                .replace("-", "").substring(0, 12).toUpperCase()
        );

        order.setRecipientName(request.getRecipientName());
        order.setPhone(request.getPhone());
        order.setShippingAddress(request.getShippingAddress());
        order.setNote(request.getNote());

        order.setTotalAmount(totalAmount);
        order.setOrderStatus("PENDING");
        order.setPaymentMethod(paymentMethod);
        order.setPaymentStatus("UNPAID");

        // 6. Lưu đơn hàng vào database
        order = orderRepository.save(order);

        // 7. Lưu từng sản phẩm và trừ tồn kho
        for (CartItemResponse cartItem : cartItems) {

            boolean stockUpdated =
                productVariantRepository.decreaseStock(
                    cartItem.getVariantId(),
                    cartItem.getQuantity()
                );

            if (!stockUpdated) {
                throw new IllegalArgumentException(
                    "Sản phẩm " + cartItem.getProductName()
                    + " không đủ tồn kho"
                );
            }

            OrderItem orderItem = new OrderItem();

            orderItem.setOrderId(order.getOrderId());
            orderItem.setVariantId(cartItem.getVariantId());

            orderItem.setProductName(cartItem.getProductName());
            orderItem.setSku(cartItem.getSku());
            orderItem.setSize(cartItem.getSize());

            orderItem.setUnitPrice(cartItem.getPrice());
            orderItem.setQuantity(cartItem.getQuantity());

            BigDecimal subtotal = cartItem.getPrice()
                .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            orderItem.setSubtotal(subtotal);

            orderItemRepository.save(orderItem);
        }

        // 8. Xóa giỏ hàng sau khi đặt hàng thành công
        cartItemRepository.clearCart(cart.getCartId());

        return order;
    }
    
    // Lấy lịch sử đơn hàng của người dùng
    public List<Order> getOrderHistory(Integer userId) {

        return orderRepository.findByUserId(userId);
    }

    // Xem chi tiết đơn hàng
    public OrderDetailResponse getOrderDetail(
            Integer userId,
            Integer orderId) {

        // Tìm đơn hàng theo ID
        Order order = orderRepository.findById(orderId);

        if (order == null) {
            throw new ResourceNotFoundException(
                "Đơn hàng không tồn tại"
            );
        }

        // Kiểm tra quyền sở hữu đơn hàng
        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException(
                "Bạn không có quyền xem đơn hàng này"
            );
        }

        // Lấy danh sách sản phẩm trong đơn hàng
        List<OrderItem> items =
            orderItemRepository.findByOrderId(orderId);

        return new OrderDetailResponse(order, items);
    }

    // ADMIN: Lấy danh sách tất cả đơn hàng
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // ADMIN: Xem chi tiết bất kỳ đơn hàng nào
    public OrderDetailResponse getAdminOrderDetail(Integer orderId) {

        // 1. Tìm đơn hàng theo ID
        Order order = orderRepository.findById(orderId);

        if (order == null) {
            throw new ResourceNotFoundException(
                "Đơn hàng không tồn tại"
            );
        }

        // 2. Lấy danh sách sản phẩm trong đơn hàng
        List<OrderItem> items =
            orderItemRepository.findByOrderId(orderId);

        // 3. Trả về thông tin chi tiết
        return new OrderDetailResponse(order, items);
    }

    // ADMIN: Cập nhật trạng thái đơn hàng
    public void updateOrderStatus(Integer orderId, String status) {

        // 1. Kiểm tra đơn hàng có tồn tại không
        Order order = orderRepository.findById(orderId);

        if (order == null) {
            throw new ResourceNotFoundException(
                "Đơn hàng không tồn tại"
            );
        }

        // 2. Danh sách trạng thái hợp lệ
        Set<String> validStatuses = Set.of(
            "PENDING",
            "CONFIRMED",
            "SHIPPING",
            "COMPLETED",
            "CANCELLED"
        );

        // 3. Chuẩn hóa trạng thái
        String normalizedStatus = status.toUpperCase().trim();

        // 4. Kiểm tra trạng thái hợp lệ
        if (!validStatuses.contains(normalizedStatus)) {
            throw new IllegalArgumentException(
                "Trạng thái đơn hàng không hợp lệ"
            );
        }

        // 5. Cập nhật trạng thái
        boolean updated = orderRepository.updateOrderStatus(
            orderId,
            normalizedStatus
        );

        if (!updated) {
            throw new IllegalArgumentException(
                "Không thể cập nhật trạng thái đơn hàng"
            );
        }
    }
}
