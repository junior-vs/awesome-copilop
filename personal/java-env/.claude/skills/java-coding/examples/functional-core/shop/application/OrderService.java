package shop.application;

import java.time.Clock;
import shop.domain.Order;
import shop.domain.OrderError;
import shop.domain.OrderRules;
import shop.domain.Result;

/** Shell: fetches, calls the pure rule, persists. Holds dependencies only. */
public final class OrderService {

    private final OrderRepository repository;
    private final Clock clock;

    public OrderService(OrderRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    public Result<Order, OrderError> pay(Long id, String transactionId) {
        return repository.findById(id)                                          // I/O
            .map(order -> OrderRules.pay(order, transactionId, clock.instant())) // pure
            .map(result -> result.map(repository::save))                        // I/O
            .orElseGet(() -> new Result.Err<>(new OrderError.NotFound(id)));
    }
}
