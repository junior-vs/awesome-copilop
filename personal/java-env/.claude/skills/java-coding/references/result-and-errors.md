# Result and Error Handling

Source: `examples/functional-core/shop/domain/Result.java`, `OrderError.java`, `OrderRules.java`, `OrderService.java`. The example compiles with `javac -source 21`.

## When to use what
| Situation | Use |
|---|---|
| Expected outcome the caller must handle (already paid, not found, invalid input) | `Result<T, E>` with a `sealed` error type |
| Value that may be absent with no reason needed | `Optional<T>` as a return type |
| Unexpected or infrastructure failure (database down, bug) | Exception, handled at the boundary |
| Programming error (null argument, broken invariant) | `Objects.requireNonNull`, compact constructor, `IllegalArgumentException` |

## Design the error type
- Use one `sealed interface` per use case or domain area (`OrderError`), with one `record` per failure carrying the data the caller needs (`NotFound(Long id)`).
- Name errors by business meaning (`AlreadyPaid`), leaving out technical causes (`SQLException`).
- Keep messages out of the domain error; the boundary chooses the text and the code.

## Compose
- `map` transforms the success value and passes an error through.
- `flatMap` chains a step that can also fail.
- `fold(onOk, onErr)` ends the chain and turns both branches into one value (an HTTP response, a message).

```java
Result<Receipt, OrderError> receipt = service.pay(id, txId)
    .flatMap(order -> issueReceipt(order))
    .map(Receipt::withTimestamp);
```

## Translate at the boundary
- Do the translation once, in the resource, controller or message handler, with a `switch` over the error type and no `default`: adding a variant becomes a compile error until it is mapped.

```java
return service.pay(id, txId).fold(
    order -> Response.ok(OrderResponse.from(order)).build(),
    error -> switch (error) {
        case OrderError.NotFound e -> Response.status(404).build();
        case OrderError.InvalidTransaction e -> Response.status(422).entity(e.reason()).build();
        case OrderError.AlreadyPaid e -> Response.status(409).build();
        case OrderError.Canceled e -> Response.status(409).build();
    });
```

## Convert at the edges
- `Optional` → `Result`: `repository.findById(id).<Result<Order, OrderError>>map(Result.Ok::new).orElseGet(() -> new Result.Err<>(new OrderError.NotFound(id)))`.
- Exception from a library → catch it in the adapter and rethrow a project exception, or return `Err` when the caller can act on it.

## Avoid
- `Result<T, Exception>`: it brings back unchecked handling with extra steps.
- A `Result` returned from a repository for plain lookups; return `Optional`.
- Catching an exception only to wrap it into `Err` when nobody can act on it.
- Mixing both styles in one use case: a method either returns `Result` or throws for the same failure.
