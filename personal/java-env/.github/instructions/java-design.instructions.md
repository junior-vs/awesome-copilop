---
description: 'Java design decisions: YAGNI before abstraction, DRY after the second occurrence, cohesion and coupling, priority between principles'
paths:
  - "**/*.java"
applyTo: '**/*.java'
trigger: glob
globs: '**/*.java'
---

# Java Design

Apply a principle only as far as a concrete, current need exists. When principles conflict, use this order: SOLID, Clean Code, YAGNI, DRY, KISS, separation of concerns. YAGNI limits the abstraction pushed by the others.

## YAGNI

- Implement only the current requirement.
- Extract an interface, generic type or reusable component at the second real use, shaped by what both uses show.
- Add extension points and configuration flags when a requirement asks for them.
- Exception: ports to infrastructure (repository, gateway, clock) get an interface from the start.

## DRY

- Extract duplicated business knowledge (rules, formulas) into one named function once the second occurrence is understood.
- Keep code that is only similar separate.

## Cohesion and coupling

- Keep every file in a module on the module's subject; code about another subject moves to its own service (a markdown parser leaves a course-registration service).
- Put behavior next to the data it uses: a class with a date field owns the date comparisons.
- Decide as close as possible to the origin of the data.
- Pass a function only the data it needs, not the whole aggregate.
- Give each class one reason to change; keep orchestration apart from rules.

## Defaults

- Name by intent with domain words (avoid `Manager`, `Helper`, `Data`); use a `record` for long parameter lists.
- Declare fields `private final` and classes `final` unless designed for extension; return `List.copyOf` for collections; use the narrowest visibility.
- Combine behavior with injected collaborators; use inheritance only for stable "is-a" relations, preferably `sealed`.
- Declare variables, parameters and returns as `List`, `Map`, `Set`.
