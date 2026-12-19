# Java Design

How to apply SOLID, Clean Code, YAGNI, DRY, KISS and the structural principles in this project. Each section gives the project's reading of the principle, checks you can run on a diff, and the trade-off.

## Priority
Apply a principle only as far as a concrete, current need exists. When principles conflict, use this order: SOLID, Clean Code, YAGNI, DRY, KISS, separation of concerns. YAGNI limits the abstraction pushed by the others: a principle never justifies a class, interface or parameter that nothing uses yet.

## 1. SOLID

### S: Single Responsibility
**Reading:** a class has one reason to change. Orchestration (fetch, call, persist) and business rules change for different reasons, so they live apart.
- Check: the class name needs no "And"; its fields are all used by every method; a change in pricing and a change in persistence touch different classes.
- Example: `OrderService` that computes discounts, persists and sends e-mail splits into a pure `DiscountRules`, the service that orchestrates, and a notification port.
- Trade-off: more small classes; split when two reasons to change are real, not when a class is merely long.

### O: Open/Closed
**Reading:** add a variant without editing the code that already works. In this project the mechanism is a `sealed` type: a new variant breaks the build at every `switch` that must handle it.
```java
sealed interface Discount {
    record None() implements Discount {}
    record Percentage(int percent) implements Discount {}
    record Fixed(java.math.BigDecimal amount) implements Discount {}
}

static java.math.BigDecimal apply(Discount discount, java.math.BigDecimal total) {
    return switch (discount) {                                  // no default: a new variant fails to compile here
        case Discount.None n -> total;
        case Discount.Percentage p -> total.subtract(total.multiply(java.math.BigDecimal.valueOf(p.percent())).movePointLeft(2));
        case Discount.Fixed f -> total.subtract(f.amount());
    };
}
```
- Check: no `if/else if` chain on a type tag or `instanceof` ladder; no `default` on a `switch` over a sealed type.
- Trade-off: the variants are closed in one module; for plug-ins from outside, use an interface with injected implementations.

### L: Liskov Substitution
**Reading:** a subtype works wherever its parent is expected, with the same preconditions and results.
- Check: no override that throws `UnsupportedOperationException`, strengthens a precondition, or returns something the parent contract forbids.
- Example: a `ReadOnlyOrderRepository implements OrderRepository` whose `save` throws breaks callers; give the read-only client a read-only interface (see I).

### I: Interface Segregation
**Reading:** clients depend on the methods they use. Keep interfaces small and role-focused.
```java
interface OrderReader { java.util.Optional<Order> findById(Long id); }
interface OrderWriter { Order save(Order order); }
```
- Check: no test double or implementation leaves methods empty or throwing.
- Trade-off: split a port when a client really needs one role; a single `OrderRepository` is right while every client uses both.

### D: Dependency Inversion
**Reading:** the domain and application depend on abstractions that they own; infrastructure implements them.
- Check: constructor injection of ports (`OrderRepository`, `Clock`); no `new` of an adapter inside a use case; the domain package imports no infrastructure (`scripts/check-domain-imports.sh`).
- Trade-off: an interface for an internal collaborator with one implementation is premature (see YAGNI); ports to infrastructure are the exception.

## 2. Clean Code
- **Names reveal intent.** Use domain words: `overdueInvoices`, not `list2`; `PaymentReconciliation`, not `PaymentManager`. Avoid noise words (`Manager`, `Helper`, `Data`, `Info`) and abbreviations.
- **One level of abstraction per method.** A method either orchestrates named steps or does detail work, not both.
- **Small methods with one purpose.** Extract when the new method has a meaningful name; avoid `step1`, `process2`.
- **Few parameters.** Group three or more related parameters into a `record` (`new DateRange(from, to)`).
- **No magic values.** Use a named constant, an enum or a sealed type (`MAX_RETRIES`, `OrderStatus`).
- **Comments explain why.** State the business reason or the trap; the code states what. Delete commented-out code.
- **Fail early.** Guard clauses at the top replace nested `else` blocks.
- Check: a reader understands each method from its name and body without scrolling; no flag parameters (`process(order, true)`): split into two methods.

## 3. YAGNI
**Reading:** build what the current requirement needs, and extract a general form at the second real use, shaped by what both uses show.
- Check: every interface has two implementations (or is a port to infrastructure); every parameter, flag and extension hook is used by a caller today; no generic type parameter with a single instantiation.
- Example: a `PaymentGateway` interface with a `BoletoGateway`, a factory and a strategy map for a single payment method stays a plain `BoletoClient` until the second method arrives.
- Exception: ports to infrastructure (repository, gateway, clock) get an interface from the start, because tests and deployment need the seam.
- Trade-off: the second use costs a small refactoring; guessing the first abstraction costs a wrong abstraction that every caller must live with.

## 4. DRY
**Reading:** one piece of business knowledge has one home. DRY is about knowledge, not about similar-looking lines.
```java
// Duplicated knowledge: the adult age lives in two places
boolean canSign(Customer c)  { return c.age() >= 18; }
boolean canBorrow(Customer c) { return c.age() >= 18 && c.income().signum() > 0; }

// One home
static boolean isAdult(Customer c) { return c.age() >= AGE_OF_MAJORITY; }
```
- Check: a rule change (a tax rate, a threshold) edits one place; two blocks that look alike but change for different reasons stay separate.
- Rule: extract after the second occurrence is understood; the third occurrence confirms the shape.
- Trade-off: a shared helper couples its callers; keep it small and named by the business concept.

## 5. KISS
**Reading:** choose the simplest solution that satisfies the requirement: a method over a pattern, a lambda over a class, a `record` over a builder.
```java
// Strategy class hierarchy for three fixed cases ...
// ... or a switch over a sealed type (see Open/Closed)

// Nested Optional chain hard to read ...
Optional<String> city = order.customer().flatMap(Customer::address).map(Address::city);
// ... split into named steps when it grows
Optional<Address> address = order.customer().flatMap(Customer::address);
Optional<String> city = address.map(Address::city);
```
- Check: a new class, layer or pattern removes a concrete problem you can name; nested streams, long `Optional` chains and deep `switch` expressions are split into named steps; a controller or application service can be the use case itself.
- Trade-off: simple today can mean a rewrite tomorrow; accept it unless the requirement already shows the second case.

## 6. Separation of Concerns
- Keep I/O, business rules and presentation in separate layers; map at the boundary (entity ↔ domain model ↔ DTO).
- Keep persistence, HTTP and serialization out of rule methods.
- Check: a rule method has no repository, HTTP client, JSON or logger in its imports.

## 7. Program to Interfaces
- Declare variables, parameters and returns as `List`, `Map`, `Set`.
- Define one port per external dependency, implemented in the infrastructure layer.
- For internal collaborators, apply YAGNI first.

## 8. Cohesion and Coupling
- Keep every file in a module on the module's subject; code about another subject moves to its own service (a markdown parser leaves a course-registration service).
- Put behavior next to the data it uses: a class with a date field owns the date comparisons.
- Decide as close as possible to the origin of the data.
- Pass a function only the data it needs, not the whole aggregate.
- Share immutable state only.

## 9. Composition over Inheritance
- Combine behavior with injected collaborators and functions.
- Reserve inheritance for stable "is-a" relations, preferably `sealed`; declare classes `final` unless designed for extension.

## 10. Encapsulation
- Declare fields `private final`; expose behavior, not state.
- Return `List.copyOf` for collections; use the narrowest visibility.
