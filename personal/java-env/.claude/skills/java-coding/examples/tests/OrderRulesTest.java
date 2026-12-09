package shop.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

// Reference example, not compiled in this repository (needs JUnit 5 on the classpath).
// Pure rules: direct call, no doubles, one test per variant of the sealed status.
class OrderRulesTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");

    @Test
    void shouldMarkOrderAsPaidWhenOrderIsCreated() {
        var order = anOrder(new OrderStatus.Created(NOW.minusSeconds(60)));

        var result = OrderRules.pay(order, "tx-1", NOW);

        assertEquals(new Result.Ok<>(order.withStatus(new OrderStatus.Paid(NOW, "tx-1"))), result);
    }

    @Test
    void shouldRejectPaymentWhenOrderIsAlreadyPaid() {
        var order = anOrder(new OrderStatus.Paid(NOW.minusSeconds(60), "tx-0"));

        var result = OrderRules.pay(order, "tx-1", NOW);

        assertEquals(new Result.Err<>(new OrderError.AlreadyPaid()), result);
    }

    @Test
    void shouldRejectPaymentWhenOrderIsCanceled() {
        var order = anOrder(new OrderStatus.Canceled(NOW.minusSeconds(60)));

        var result = OrderRules.pay(order, "tx-1", NOW);

        assertEquals(new Result.Err<>(new OrderError.Canceled()), result);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t"})
    void shouldRejectPaymentWhenTransactionIdIsBlank(String transactionId) {
        var order = anOrder(new OrderStatus.Created(NOW));

        var result = OrderRules.pay(order, transactionId, NOW);

        assertEquals(new Result.Err<>(new OrderError.InvalidTransaction("transaction id is required")), result);
    }

    private static Order anOrder(OrderStatus status) {
        return new Order(1L, "c-1", new BigDecimal("10.00"), status);
    }
}
