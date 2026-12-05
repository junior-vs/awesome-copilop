---
description: 'Java 21 functional core with object-oriented shell: pure functions, records, sealed types, pattern matching, Result, streams, virtual threads, layers, DTOs, JPA mapping'
paths:
  - "**/*.java"
applyTo: '**/*.java'
trigger: glob
globs: '**/*.java'
---

# Java 21: Functional Core, Object-Oriented Shell

Compile with `--release 21`. Use final Java 21 features; leave preview features (unnamed patterns `_`, string templates, scoped values, structured concurrency) off unless the build enables `--enable-preview`. Model state and identity (entities, connections, lifecycle) as objects; write rules, calculations and validations as pure functions.

## Pure functions

- Write business rules as `static` methods in `final` classes with a private constructor.
- Depend only on parameters; receive `Instant`, `UUID` and random values as arguments.
- Turn instance methods that ignore object state into static functions.

## Data and pattern matching

- Use `record` for value objects, DTOs and domain models; validate invariants in the compact constructor.
- Return a new instance (`withStatus`) instead of mutating; use `List.of`, `Map.of`, `stream.toList()`.
- Model variants with `sealed interface` + `record`, and consume them with a `switch` expression without `default`, so the compiler checks exhaustiveness.
- Deconstruct with record patterns (`case Ok<Order, OrderError>(var order) -> ...`) and add `when` guards for extra conditions.
- Use pattern `instanceof` instead of cast; use `getFirst()`, `getLast()` and `reversed()` on sequenced collections; use text blocks for multi-line literals.

## Absence and errors

- Use `Optional<T>` as a return type only.
- Return expected business errors as the project's `Result`/`Either`; if none exists, create a small `sealed interface Result<T, E>` with `Ok` and `Err` records (Vavr only if already a dependency).
- Reserve exceptions for unexpected and infrastructure failures.

## Functions and streams

- Receive a `Function`, `Predicate` or `Supplier` for a single behavior without a domain name; create an interface for a domain-named contract, several methods, or a port.
- Move lambdas longer than a few lines into named methods.
- Use `map`, `filter`, `collect`, `groupingBy` instead of loops with mutable accumulators; keep stages free of side effects.

## Concurrency (virtual threads)

- Run blocking I/O on virtual threads (`Executors.newVirtualThreadPerTaskExecutor()`, or the Spring Boot virtual-thread property on Boot 3.2+); create one per task and never pool them.
- Guard blocking sections with `ReentrantLock` in place of `synchronized`, which pins the carrier thread on Java 21.
- Keep `ThreadLocal` state small; pass context as parameters.

## Layers

- Controller/handler (I/O) → application service (orchestrates) → pure domain functions.
- Controllers and application services run the effects (database, network, events, clock); the domain package imports no infrastructure.
- Inject `Clock`, repositories and gateways through the constructor; pass the current time to rules as a parameter.

```java
public static Result<Order, OrderError> pay(Order order, String txId, Instant now) {
    return switch (order.status()) {
        case OrderStatus.Created c  -> new Result.Ok<>(order.withStatus(new OrderStatus.Paid(now, txId)));
        case OrderStatus.Paid p     -> new Result.Err<>(new OrderError.AlreadyPaid());
        case OrderStatus.Canceled x -> new Result.Err<>(new OrderError.Canceled());
    };
}

public Result<Order, OrderError> pay(Long id, String txId) {               // application service
    return repository.findById(id)                                         // I/O
        .map(order -> OrderRules.pay(order, txId, clock.instant()))        // pure
        .map(result -> result.map(repository::save))                      // I/O
        .orElseGet(() -> new Result.Err<>(new OrderError.NotFound(id)));
}
```

## Use cases, DTOs, persistence

- Give each use case its own class (`NewAccountUseCase`) whose fields are all dependencies used by every method; group by use case, not by resource.
- Declare request DTOs as `record`; allow validation, derived values and `toModel(...)` on their own data; keep I/O and rules that need other aggregates out of them.
- Keep mutable JPA entities in the persistence layer and map to an immutable domain `record` at the boundary.
- Enforce the domain-imports-no-infrastructure rule with ArchUnit.
