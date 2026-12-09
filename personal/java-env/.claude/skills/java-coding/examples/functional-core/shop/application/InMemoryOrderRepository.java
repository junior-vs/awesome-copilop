package shop.application;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import shop.domain.Order;

/** Fake: a working lightweight implementation shared by many tests. */
public final class InMemoryOrderRepository implements OrderRepository {

    private final Map<Long, Order> store = new HashMap<>();

    @Override
    public Optional<Order> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Order save(Order order) {
        store.put(order.id(), order);
        return order;
    }
}
