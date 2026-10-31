
package football_shop_backend.dto;

import football_shop_backend.entity.Order;
import football_shop_backend.entity.OrderItem;

import java.util.List;

public class OrderDetailResponse {

    private Order order;
    private List<OrderItem> items;

    public OrderDetailResponse(
            Order order,
            List<OrderItem> items) {

        this.order = order;
        this.items = items;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
}
