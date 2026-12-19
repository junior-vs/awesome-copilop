package shop.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record Order(Long id, String customerId, BigDecimal total, OrderStatus status) {

    public Order {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(customerId, "customerId");
        Objects.requireNonNull(status, "status");
        if (total == null || total.signum() < 0) {
            throw new IllegalArgumentException("total must be zero or positive");
        }
    }

    public Order withStatus(OrderStatus newStatus) {
        return new Order(id, customerId, total, newStatus);
    }
}
