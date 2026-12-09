package shop.domain;

import java.time.Instant;

public sealed interface OrderStatus {
    record Created(Instant at) implements OrderStatus {}
    record Paid(Instant at, String transactionId) implements OrderStatus {}
    record Canceled(Instant at) implements OrderStatus {}
}
