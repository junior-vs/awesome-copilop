# Quality: Complexity, Logging, Conventions

## Complexity limits (measured by Sonar `java:S3776` and CI)
| Metric | Unit | Limit |
|---|---|---|
| Cognitive Complexity | method | 15 |
| Lines of code | file | 200 |
| ICP (CDD) | file | 15 in a new project; in a legacy project, the ICP of its 5th most complex class |

- Cognitive Complexity: +1 plus nesting level for `if`, ternary, `switch`, loops, `catch`; +1 flat for `else if`, `else`, each sequence of identical `&&`/`||`, each recursion-cycle method, labeled `break`/`continue`; nesting grows inside lambdas; `try`, `finally` and early `return` score 0.
- ICP: +1 each for `if`, `else if`, `else`, ternary, `switch` (all cases together), loop, `try/catch`, and for each distinct project class referenced (JDK, framework and third-party types and lambdas do not count).
- Refactor first when a change would push a method or file over its limit, or when the method is above 80% of it: guard clauses, named predicates, `sealed` + `switch`, a record for the needed data, or a new class by responsibility (private methods do not lower ICP).
- State before and after scores when a refactoring is driven by a limit.
- Keep a cohesive file over the limit when splitting hurts readability, and state the reason in one line.

## Logging
- Use SLF4J parameterized messages: `log.info("order paid orderId={}", id)`; include an identifying field in every entry.
- `INFO` before and after external calls, `INFO` after state changes, `ERROR` for handled errors, `DEBUG` sparingly on likely problem paths; pure domain functions stay silent.
- Mask secrets and personal data; log an exception where it is handled, or rethrow it without logging, never both.

## Conventions
- Validate input at the boundary; build queries with bind parameters; read secrets from configuration.
- Represent money as `BigDecimal` or a `Money` record; represent time as `Instant`, `LocalDate` or a `Clock`.
- Map exceptions to protocol responses in one place; put transaction boundaries on application services, outside controllers and domain functions.
- Ask before adding a dependency; add a new migration instead of editing an applied one.
- Prefer `record` over Lombok `@Data`; use Lombok only where the project already does.
- Format with the project formatter and leave untouched code as it is.
