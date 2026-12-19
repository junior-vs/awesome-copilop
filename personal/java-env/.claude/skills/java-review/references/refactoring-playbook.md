# Refactoring Playbook

Each recipe lists the symptom, the move, the cost and the test it needs first.

| Symptom | Move | Trade-off | Test first |
| --- | --- | --- | --- |
| Method mixes I/O and rules | Extract the rule into a pure `static` function; the method fetches, calls it, persists | One more class; callers keep the same signature | Test the function by direct call; keep the existing service test |
| `if / else if` on a type or status | `sealed interface` + `record` variants and a `switch` without `default` | Compiler now forces every `switch` to handle new variants | One case per variant |
| Rule reads `Instant.now()`, `UUID.randomUUID()` or a static | Pass the value as a parameter; inject `Clock` in the shell | Wider signatures | Fixed `Clock`/value in tests |
| Exceptions for expected business outcomes | Return `Result<T, E>` with a `sealed` error type | Callers must handle both branches; a boundary translates to HTTP | One case per error variant |
| Behavior in a service that reads another class's fields | Move the method to the class that owns the data | Public API of the entity grows | Test the moved method directly |
| Boolean flag parameters | Split into named methods or a `sealed` mode type | More methods | One test per mode |
| God service | Split by use case: one class per use case with only its dependencies | More files; wiring changes | Existing tests per use case |
| Deep nesting or long boolean chains | Guard clauses; named predicates; extract the inner block | None if names are meaningful | Boundary and MC/DC cases for the decision |
| Loop with mutable accumulator | Stream with `groupingBy`/`reducing`, only when it reads clearer | Streams can hide cost in hot paths | Compare outputs on the same inputs |
| Getter/setter class used as data | `record` with `with` copies | Frameworks that need no-arg constructors keep a mutable entity at the edge | Equality and invariants in the compact constructor |
| `Date`/`Calendar`/`SimpleDateFormat` | `java.time` types | Conversion at legacy boundaries | Round-trip tests at the boundary |
| Blocking calls on a pooled thread executor | Virtual threads, one per task (guard blocking sections with `ReentrantLock` on Java 21) | Different thread dump shape | Existing concurrency tests plus a load check |
| Mocks of domain objects | Real records or entities with builders; mock only ports | Test data builders to write | The same assertions, fewer mocks |

## Legacy code without tests

1. Write characterization tests: call the code with representative inputs and assert on the current outputs and side effects.
2. Run them green on the unchanged code.
3. Refactor in steps small enough to revert alone.
4. Keep the characterization tests until proper behavior tests replace them.

## Stop conditions

- A finding needs a public API or schema change: report it as a proposal with the migration cost and wait for approval.
- Tests fail after a step and the cause is not clear in one attempt: revert that step and report.
