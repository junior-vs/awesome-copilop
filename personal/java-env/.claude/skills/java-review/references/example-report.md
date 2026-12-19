# Example Improve Report

Scope: `examples/before-after/PaymentServiceBefore.java` in the `java-coding` skill. This is the shape and depth to aim for.

````markdown
# Java Improvement Report: PaymentServiceBefore
Evidence: no tests found · `check-domain-imports.sh` not applicable (no domain package) · 1 file read

## Top wins
1. Extract the payment rule into a pure function: testable without a repository.
2. Replace the String status with a sealed type: invalid states become compile errors.
3. Stop reading the clock and printing inside the rule.

## Findings (ranked by impact for the effort)
### J1 [impact: high · effort: low] Rule mixed with I/O — `PaymentServiceBefore.java:30-50`
- **Evidence:** `pay` fetches, validates, mutates the order, calls `Instant.now()`, saves and prints in one method.
- **Why:** functional core / object-oriented shell: a rule that only depends on its parameters is tested by direct call.
- **Suggestion:** `OrderRules.pay(order, txId, now)` returns the new order; the service fetches, calls it and saves (`examples/functional-core`).
- **Trade-off:** one more class; the service keeps the same public signature if the exceptions stay.
- **Safety net:** none exists; write characterization tests for the five outcomes first (`CharacterizationDemo` shows them).

### J2 [impact: high · effort: medium] String status — `PaymentServiceBefore.java:38-40`
- **Evidence:** `equals("PAID")` and `equals("CANCELED")` chain; a typo or a new status compiles and fails at runtime.
- **Why:** make invalid states unrepresentable; `switch` over a sealed type is checked for exhaustiveness.
- **Suggestion:** `sealed interface OrderStatus` with `Created`, `Paid`, `Canceled` records.
- **Trade-off:** the persistence layer needs a mapping from the stored string to the type.
- **Safety net:** one test per variant.

### J3 [impact: medium · effort: medium] Exceptions as business outcomes — `PaymentServiceBefore.java:33-41`
- **Evidence:** four expected outcomes (not found, blank tx, already paid, canceled) are thrown as `IllegalStateException`/`IllegalArgumentException`.
- **Why:** expected failures are part of the contract; `Result` with a sealed error type forces the caller to handle each one.
- **Suggestion:** return `Result<Order, OrderError>`; translate once at the boundary.
- **Trade-off:** changes the public contract of `pay`; every caller changes. Report as a proposal and wait for approval.
- **Safety net:** callers' tests; list the callers before starting.

### J4 [impact: low · effort: low] Hidden clock and `System.out` — `PaymentServiceBefore.java:44,47`
- **Evidence:** `Instant.now()` and `System.out.println` inside the method.
- **Why:** time as a parameter makes the rule deterministic; logging belongs to the service through the project's logger.
- **Suggestion:** pass `Instant` (or inject `Clock`); log with SLF4J parameterized messages.
- **Trade-off:** none worth noting.
- **Safety net:** fixed `Clock` in the service test.

## Left alone
- Cognitive Complexity of `pay` is ~6, under the limit of 15: complexity is not the problem here.
- The mutable `LegacyOrder` stays until the persistence mapping (J2) is decided.

## Next step
Nothing was changed. Reply with the IDs to apply (for example "apply J1, J2, J4"), or ask for J3 after the callers are listed.
````
