# Complexity Scoring, Worked

Tools measure these numbers in CI (Sonar `java:S3776`); use this page to estimate a change before you write it. Numbers computed by hand carry `~`.

## Cognitive Complexity: the legacy method
Source: `examples/before-after/PaymentServiceBefore.java`, method `pay`.

| Line | Construct | Points |
|---|---|---|
| `if (order == null)` | `if` at nesting 0 | +1 |
| `if (txId == null \|\| txId.isBlank())` | `if` +1, one `\|\|` sequence +1 | +2 |
| `if (order.getStatus().equals("PAID"))` | `if` | +1 |
| `else if (... "CANCELED")` | hybrid | +1 |
| `else` | hybrid | +1 |
| Total | | **~6** |

## After the refactoring
| Unit | Construct | Points |
|---|---|---|
| `OrderRules.pay` | `if` +1, `\|\|` +1, `switch` +1 | ~3 |
| `OrderService.pay` | `Optional` chain and lambdas | 0 |

## ICP (CDD): same code
| Unit | Conditionals | Coupling (project types) | ICP |
|---|---|---|---|
| `PaymentServiceBefore` | 5 (`if`, `if`, `if`, `else if`, `else`) | `LegacyOrder` | ~6 |
| `OrderRules` | 2 (`if`, `switch`) | `Order`, `OrderStatus`, `OrderError`, `Result` | ~6 |
| `OrderService` | 0 | `OrderRepository`, `Order`, `OrderError`, `OrderRules`, `Result` | ~5 |

Count nested types of one top-level type as one reference.

## What the numbers say
- The score of the method barely changed: the original was already under the limit. The gain is structural: the rule is pure and testable alone, the status is a closed type, and the service holds no rules.
- Treat a metric as evidence, not as the goal: report the structural gain when the score does not move.

## Reduction moves with expected effect
| Move | Effect on Cognitive Complexity |
|---|---|
| Guard clause replaces `else` nesting | Removes nesting increments inside the guarded block |
| Extract a named `boolean` for a long `&&`/`\|\|` chain | The chain scores once, in one place |
| `if / else if` on one variable → `switch` | Chain of N points becomes +1 |
| Loop with conditions → stream with named predicates | Nested increments disappear; the lambda body keeps its own score |
| Extract a private method | Moves points to the new method; ICP of the file stays the same |
| Extract a class by responsibility | Lowers the ICP of the original file |
