---
name: java-coding
description: Use when writing, changing, refactoring, testing or debugging Java code (.java, Maven, Gradle, JUnit, Mockito, Quarkus, Spring Batch). Applies Java 21 conventions: functional core with records and sealed types, design and complexity limits, test strategy.
---

# Java Coding

Baseline: Java 21 (`--release 21`, no preview features). Project conventions found in the code override these rules; say so when they differ.

## Workflow
1. **Understand.** Read the touched code, its tests and its neighbors; confirm the build tool and framework (Quarkus, Spring Batch).
2. **Plan** in a few lines: the behavior, the files, and the test that proves it. Use `references/checklist.md` ("Before coding").
3. **Test first for bugs** (failing regression test); for features, write each behavior's test together with the code. Code without tests gets characterization tests first.
4. **Implement** the smallest change: write the algorithm first, reorganize after it works.
5. **Measure** when the change touches a method or file near a limit (`references/quality.md`, `references/complexity-scoring.md`).
6. **Verify:** `scripts/check-domain-imports.sh`, `scripts/check-file-size.sh`, unit tests of the touched module, then the full build (commands in `AGENTS.md`).
7. **Report:** what changed, tests run and their result, and any rule kept broken with a one-line reason.

## Rules (load what the task touches)
| Task | Read |
|---|---|
| Structure, abstractions, class boundaries | `references/design.md` |
| Domain rules, records, sealed types, streams, layers, DTOs, persistence | `references/functional.md` |
| Expected errors, `Result`, translating errors at the boundary | `references/result-and-errors.md` |
| Writing or changing tests and mocks | `references/testing.md` |
| Decisions with several conditions, comparisons | `references/mcdc-and-boundaries.md` |
| Complexity limits, logging, security, conventions | `references/quality.md` |
| Scoring a method or file by hand, reduction moves | `references/complexity-scoring.md` |
| Quarkus code and tests | `references/quarkus.md` |
| Batch jobs (Spring Batch) | `references/batch.md` |
| Phase-by-phase checks | `references/checklist.md` |
| Evaluating existing code, suggesting improvements, reviewing a diff | skill `java-review` |

A feature with tests reads `functional.md` and `testing.md`; a Quarkus endpoint adds `quarkus.md` and `result-and-errors.md`.

## Examples (compiled with `javac -source 21`, except `tests/`)
- `examples/functional-core/`: `Result`, sealed `OrderStatus` and `OrderError`, record `Order`, pure `OrderRules`, port `OrderRepository`, shell `OrderService`, fake `InMemoryOrderRepository`.
- `examples/before-after/`: `PaymentServiceBefore` (effects mixed with rules) and `CharacterizationDemo`, which pins the legacy outcomes and shows the refactored service returns the same ones.
- `examples/tests/`: JUnit 5 and Mockito tests for the same code (pure rule, service with a fake and a fixed `Clock`, a mock only to force a failure).

## Scripts (run from the project root)
- `scripts/check-domain-imports.sh [src/main/java]`: fails when a `domain` class imports persistence, web, CDI, Spring, JSON or logging types.
- `scripts/check-file-size.sh [src/main/java] [200]`: lists files above the line limit.

## Quick checklist
- Rules are pure `static` functions; services and controllers run the effects.
- Data is `record`; variants are `sealed` + `switch` without `default`; copies via `withX`.
- Expected business errors return `Result<T, E>`; exceptions are for unexpected failures.
- Abstractions start at the second real use; ports to infrastructure are the exception.
- Tests use real collaborators; a slow resource gets a fake first, then a mock.
- Methods stay at 15 Cognitive Complexity or less; files at 200 lines or less.
- Money is `BigDecimal`; time arrives as `Instant` or `Clock`; secrets stay out of code and logs.
