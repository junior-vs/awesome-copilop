package shop.domain;

import java.time.Instant;

/** Pure business rules: no I/O, no clock, no mutation. */
public final class OrderRules {

    private OrderRules() {}

    public static Result<Order, OrderError> pay(Order order, String transactionId, Instant now) {
        if (transactionId == null || transactionId.isBlank()) {
            return new Result.Err<>(new OrderError.InvalidTransaction("transaction id is required"));
        }
        return switch (order.status()) {
            case OrderStatus.Created created -> new Result.Ok<>(order.withStatus(new OrderStatus.Paid(now, transactionId)));
            case OrderStatus.Paid paid -> new Result.Err<>(new OrderError.AlreadyPaid());
            case OrderStatus.Canceled canceled -> new Result.Err<>(new OrderError.Canceled());
        };
    }
}
