# Java 21: Functional Core, Object-Oriented Shell

**Reading.** Business rules are pure functions: the same inputs give the same output, nothing is read from the environment and nothing is changed. Objects hold what has identity and a lifecycle (entities, connections, services with their dependencies). The payoff: a rule is tested by a direct call, cannot hide a clock or a database, and moves between modules without wiring. Keep purity where it helps clarity; leave it where it would obscure the code.

Compile with `--release 21`; leave preview features off unless the build enables `--enable-preview`. Source for the snippets: `examples/functional-core/`.

## 1. Pure functions
- Write business rules as `static` methods in `final` classes with a private constructor.
- Depend only on parameters; receive `Instant`, `UUID` and random values as arguments.
- Turn instance methods that ignore object state into static functions.
- Check: the rule's imports contain no repository, HTTP client, logger or `Clock`; it calls no `Instant.now()`, `UUID.randomUUID()` or static mutable state; it never changes an argument.
- Example: `OrderRules.pay(order, transactionId, now)` returns a new `Order` or an error (`domain/OrderRules.java`).
- Trade-off: signatures grow (the clock, the id generator become parameters). Group parameters that travel together in a `record`.

## 2. Immutable data
- Use `record` for value objects, DTOs and domain models; validate invariants in the compact constructor.
- Return a new instance (`withStatus`) instead of mutating; use `List.of`, `Map.of`, `stream.toList()`.
- Copy collection components in the constructor, because a record is shallowly immutable:
```java
public record Invoice(String id, List<Line> lines) {
    public Invoice {
        lines = List.copyOf(lines);
    }
}
```
- Check: no setters in new classes; every collection component is copied; invalid states throw in the constructor.
- Trade-off: persistence frameworks need mutable entities with no-arg constructors. Keep those at the edge (persistence layer) and map to records at the boundary.

## 3. Sealed types and pattern matching
- Model variants with `sealed interface` + `record`, and consume them with a `switch` expression without `default`, so the compiler checks exhaustiveness.
- Deconstruct with record patterns and add `when` guards for extra conditions.
- Use pattern `instanceof` instead of a cast; use `getFirst()`, `getLast()`, `reversed()` on sequenced collections; use text blocks for multi-line literals.
```java
static String label(Result<Order, OrderError> result) {
    return switch (result) {
        case Result.Ok<Order, OrderError>(var order) when order.total().signum() == 0 -> "free order";
        case Result.Ok<Order, OrderError>(var order) -> "order " + order.id();
        case Result.Err<Order, OrderError>(var error) -> "error " + error;
    };
}
```
- Check: a new variant makes the build fail at every `switch` that must handle it; no `default` on a sealed `switch`; a guarded case comes before the unguarded case of the same pattern.
- Trade-off: the permitted variants live in one module. Use an interface with injected implementations for plug-ins that arrive from outside.

## 4. Absence and errors
- Use `Optional<T>` as a return type only.
- Return expected business errors as the project's `Result`/`Either`; reserve exceptions for unexpected and infrastructure failures. Details and the boundary translation: `references/result-and-errors.md`.

## 5. Functions and streams
- Receive a `Function`, `Predicate` or `Supplier` for a single behavior without a domain name; create an interface for a domain-named contract, several methods, or a port.
- Move lambdas longer than a few lines into named methods.
- Use `map`, `filter`, `collect`, `groupingBy` instead of loops with mutable accumulators; keep stages free of side effects.
```java
Map<String, BigDecimal> totalByCustomer = orders.stream()
    .filter(order -> order.status() instanceof OrderStatus.Paid)
    .collect(Collectors.groupingBy(
        Order::customerId,
        Collectors.reducing(BigDecimal.ZERO, Order::total, BigDecimal::add)));
```
- Check: no `forEach` that adds to an outside collection; no `peek` outside debugging; `parallelStream` only after a measurement.
- Trade-off: a stream can hide cost in a hot path and read worse than a loop that needs an index or an early exit; keep the loop then.

## 6. Virtual threads
**Reading.** A virtual thread makes blocking I/O cheap, so a task gets its own thread and pooling becomes a mistake.
```java
try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
    var futures = ids.stream()
        .map(id -> executor.submit(() -> client.fetch(id)))
        .toList();
    for (var future : futures) {
        results.add(future.get());
    }
}
```
- Check: one virtual thread per task, never pooled; `ThreadLocal` state stays small; context travels as parameters.
- Java 21 only: guard blocking sections with `ReentrantLock` instead of `synchronized`, which pins the carrier thread. JDK 24 and later removed this pinning.
- Modules compiled with Java 25: everything above applies; unnamed variables and patterns (`_`) are final since Java 22; scoped values and flexible constructor bodies are final in Java 25; structured concurrency is still preview in Java 25, so leave it off.
- Trade-off: CPU-bound work gains nothing from virtual threads; keep a bounded platform-thread pool for it.

## 7. Layers: the shell around the core
- Controller/handler (I/O) → application service (orchestrates) → pure domain functions.
- Controllers and application services run the effects (database, network, events, clock); the domain package imports no infrastructure.
- Inject `Clock`, repositories and gateways through the constructor; pass the current time to rules as a parameter.
- Give each use case its own class (`NewAccountUseCase`) whose fields are all dependencies used by every method; group by use case, not by resource.
- Declare request DTOs as `record`; allow validation, derived values and `toModel(...)` on their own data; keep I/O and rules that need other aggregates out of them.
- Keep mutable persistence entities in the persistence layer and map to an immutable domain `record` at the boundary.
- Check: `scripts/check-domain-imports.sh` passes; enforce it as an ArchUnit test too.
- Example: `application/OrderService.java` fetches, calls `OrderRules.pay`, persists.
- Trade-off: more classes and a mapping step at the persistence boundary; both cost less than rules that need a database to be tested.
