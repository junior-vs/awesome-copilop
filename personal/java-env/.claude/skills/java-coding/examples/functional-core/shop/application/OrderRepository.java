package shop.application;

import java.util.Optional;
import shop.domain.Order;

/** Port to persistence, implemented in the infrastructure layer. */
public interface OrderRepository {
    Optional<Order> findById(Long id);

    Order save(Order order);
}
