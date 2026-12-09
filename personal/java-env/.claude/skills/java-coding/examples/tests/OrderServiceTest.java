package shop.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import shop.domain.Order;
import shop.domain.OrderError;
import shop.domain.OrderStatus;
import shop.domain.Result;

// Reference example, not compiled in this repository (needs JUnit 5 and Mockito).
// Real collaborators: a fake repository and a fixed Clock; a mock only to force a failure.
class OrderServiceTest {

    private static final Instant NOW = Instant.parse("2026-01-01T10:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);

    private InMemoryOrderRepository repository;
    private OrderService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryOrderRepository();
        service = new OrderService(repository, CLOCK);
    }

    @Test
    void shouldPersistPaidOrderWhenOrderIsCreated() {
        repository.save(anOrder(1L, new OrderStatus.Created(NOW)));

        var result = service.pay(1L, "tx-1");

        var ok = assertInstanceOf(Result.Ok.class, result);
        assertEquals(ok.value(), repository.findById(1L).orElseThrow());
    }

    @Test
    void shouldReturnNotFoundWhenOrderDoesNotExist() {
        var result = service.pay(9L, "tx-1");

        assertEquals(new Result.Err<>(new OrderError.NotFound(9L)), result);
    }

    @Test
    void shouldPropagateRepositoryFailureWhenDatabaseIsDown() {
        var failing = mock(OrderRepository.class);                 // mock: force an error
        when(failing.findById(1L)).thenThrow(new IllegalStateException("db down"));
        var failingService = new OrderService(failing, CLOCK);

        assertThrows(IllegalStateException.class, () -> failingService.pay(1L, "tx-1"));
    }

    private static Order anOrder(Long id, OrderStatus status) {
        return new Order(id, "c-1", new BigDecimal("10.00"), status);
    }
}
