
# Checklist

## Review mode: severity

**Blocking (request changes)**

- Secrets, tokens or personal data in code, tests or logs.
- SQL built by string concatenation; unvalidated input reaching persistence or the filesystem.
- Money as `double`/`float`; time read from `Instant.now()` inside rules.
- Domain code importing infrastructure; business rules mixed with I/O; rules that mutate their arguments.
- A `catch` that logs at `ERROR` and rethrows; swallowed exceptions; `null` returned as an error signal.
- A transaction boundary on a controller or a domain function.
- New dependency or edited applied migration without a stated reason.
- Changed behavior with no test that fails without the change; bug fix without a regression test.

**Important (fix before merge)**

- Cognitive Complexity above 15, file above 200 lines, or logic added to a method near its limit.
- `if / else if` on variants where `sealed` + `switch` fits; `default` on a `switch` over a sealed type.
- Mutable state shared across calls; setters on new classes; `Optional` in fields or parameters.
- Abstraction with a single use (interface, generic type, hook, flag).
- Duplicated business rule; class mixing unrelated responsibilities; behavior away from its data.
- External call without `INFO` entries before and after; non-parameterized log messages.
- Java 21 misuse: preview features without `--enable-preview`; pooled virtual threads; blocking inside `synchronized` on Java 21.

**Tests**

- Assertions that check nothing; tests tied to implementation (private methods, call order, verified queries).
- Mocks of records, DTOs, entities or the class under test; more than three mocks in one test.
- `Thread.sleep`, `Instant.now()`, unseeded randomness, shared mutable state, `@Disabled` without an issue.
- Missing boundary cases for new comparisons; missing test per branch of a new `switch`.

**Suggestions:** names that hide intent, magic numbers, lambdas worth naming, long parameter lists that belong in a `record`.

## Improve mode: six lenses

1. **Design:** cohesion (behavior next to its data, one subject per module), premature or missing abstractions (YAGNI), god classes, anemic models.
2. **Functional core:** rules entangled with I/O, hidden clock/random/global state, mutation of arguments, exceptions as control flow, `null` signalling errors.
3. **Complexity:** methods above the limits; compute the Cognitive Complexity before and after for each proposal.
4. **Tests:** untested branches and boundaries, missing MC/DC for decisions with three or more conditions, over-mocking, slow tests that could be pure.
5. **Modernization (Java 21 baseline):** classes that should be `record`, `if/else` chains for `sealed` + pattern `switch`, casts for pattern `instanceof`, `java.util.Date`/`Calendar` for `java.time`, anonymous classes for lambdas, `ArrayList`-typed signatures for `List`, blocking thread pools for virtual threads. In Java 25 modules, `_` and scoped values are available.
6. **Stack:** Quarkus (constructor injection, mappers, test scope), batch (idempotent items, skip/retry policy, restartability), persistence (bind parameters, pagination, `BigDecimal` for money).

# Coding Checklist

Tick each item before moving to the next phase; skip an item only with a one-line reason.

## Before coding

- [ ] The behavior to add or change is stated in one or two sentences.
- [ ] The touched classes, their tests and a neighbor class were read; build tool, framework and Java release are confirmed.
- [ ] The test that proves the behavior is chosen: pure function, service with a fake, or adapter with Testcontainers.
- [ ] Code without tests that pin its current behavior has characterization tests running green.
- [ ] A public API, schema or contract change is flagged for approval before it is made.

## While coding

- [ ] The rule is a pure `static` function; the service fetches, calls it and persists.
- [ ] Data is a `record`; variants are `sealed` + `switch` without `default`.
- [ ] Time, UUIDs and randomness arrive as parameters or an injected `Clock`.
- [ ] Expected failures return `Result`; exceptions stay for unexpected failures.
- [ ] No interface, generic or flag was added without a second use (ports to infrastructure excepted).
- [ ] Money is `BigDecimal`; queries use bind parameters; no secret or personal data in code or logs.
- [ ] A method near 12 points of Cognitive Complexity got guard clauses or extraction before growing.

## Before finishing

- [ ] Each changed behavior has a test that fails without the change (regression test for bugs).
- [ ] Each `switch` over a sealed type has a test per variant; each decision with three or more conditions has MC/DC cases; each new comparison has boundary cases.
- [ ] `scripts/check-domain-imports.sh` and `scripts/check-file-size.sh` pass; Sonar and ArchUnit are green when configured.
- [ ] Unit tests of the touched module pass, then the full build.
- [ ] The report lists what changed, tests run and result, and any rule kept broken with its reason.
