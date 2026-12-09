package shop.domain;

public sealed interface OrderError {
    record NotFound(Long id) implements OrderError {}
    record InvalidTransaction(String reason) implements OrderError {}
    record AlreadyPaid() implements OrderError {}
    record Canceled() implements OrderError {}
}
