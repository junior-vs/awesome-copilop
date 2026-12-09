package demo;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import legacy.PaymentServiceBefore;
import legacy.PaymentServiceBefore.LegacyOrder;
import shop.application.InMemoryOrderRepository;
import shop.application.OrderService;
import shop.domain.Order;
import shop.domain.OrderError;
import shop.domain.OrderStatus;
import shop.domain.Result;

/**
 * Pins the legacy behavior and shows the refactored service gives the same outcomes.
 * Run: java -cp out demo.CharacterizationDemo
 */
public final class CharacterizationDemo {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

    public static void main(String[] args) {
        var legacy = new PaymentServiceBefore();
        legacy.put(new LegacyOrder(1L, "CREATED"));
        legacy.put(new LegacyOrder(2L, "PAID"));
        legacy.put(new LegacyOrder(3L, "CANCELED"));

        var repository = new InMemoryOrderRepository();
        repository.save(order(1L, new OrderStatus.Created(NOW)));
        repository.save(order(2L, new OrderStatus.Paid(NOW, "tx-0")));
        repository.save(order(3L, new OrderStatus.Canceled(NOW)));
        var service = new OrderService(repository, Clock.fixed(NOW, ZoneOffset.UTC));

        check("created -> paid", legacyOutcome(legacy, 1L, "tx-1"), modernOutcome(service, 1L, "tx-1"));
        check("already paid", legacyOutcome(legacy, 2L, "tx-1"), modernOutcome(service, 2L, "tx-1"));
        check("canceled", legacyOutcome(legacy, 3L, "tx-1"), modernOutcome(service, 3L, "tx-1"));
        check("not found", legacyOutcome(legacy, 9L, "tx-1"), modernOutcome(service, 9L, "tx-1"));
        check("blank tx", legacyOutcome(legacy, 1L, " "), modernOutcome(service, 1L, " "));
    }

    private static String legacyOutcome(PaymentServiceBefore legacy, Long id, String tx) {
        try {
            legacy.pay(id, tx);
            return "PAID";
        } catch (IllegalStateException | IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    private static String modernOutcome(OrderService service, Long id, String tx) {
        return service.pay(id, tx).fold(
            order -> "PAID",
            error -> switch (error) {
                case OrderError.NotFound nf -> "order not found";
                case OrderError.InvalidTransaction it -> it.reason();
                case OrderError.AlreadyPaid ap -> "order already paid";
                case OrderError.Canceled c -> "order canceled";
            });
    }

    private static void check(String name, String legacy, String modern) {
        var verdict = legacy.equals(modern) ? "SAME" : "DIFFERENT";
        System.out.printf("%-14s legacy=%-26s modern=%-26s %s%n", name, legacy, modern, verdict);
    }

    private static Order order(Long id, OrderStatus status) {
        return new Order(id, "c-1", new BigDecimal("10.00"), status);
    }
}
