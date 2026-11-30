# AGENTS.md

> Fill the `<...>` placeholders and delete what does not apply. Read by Claude Code (via `CLAUDE.md`), GitHub Copilot and Antigravity.

## Stack
- Java 21 (`--release 21`, no preview features), `<Spring Boot 3.2 or later>`, build with `<Maven | Gradle>`.
- Tests: JUnit 5, Mockito 5, `<AssertJ | JUnit assertions>`, Testcontainers for adapters.
- Packages: `<root.package>` with `domain` (pure rules), `application` (use cases), `infrastructure` (adapters, JPA), `web` (controllers).

## Commands (non-interactive only)
| Task | Maven | Gradle |
|---|---|---|
| Unit tests | `mvn -B test` | `./gradlew test --console=plain` |
| Full build + integration tests | `mvn -B verify` | `./gradlew check --console=plain` |
| Format | `mvn -B spotless:apply` | `./gradlew spotlessApply` |

- Run the unit tests of the touched module before declaring a task done; run the full build before a pull request.
- Leave long-running processes (`spring-boot:run`, `bootRun`) to the user.

## Boundaries
- Leave `.env*`, `application-*.yml` with credentials, `.git/` and generated sources untouched.
- Ask before adding a dependency, deleting a file or editing an applied database migration (Flyway/Liquibase: add a new one).
- Keep changes surgical: touch only what the task needs; format with the project formatter.
- Project conventions found in the code override the rules below; say so when they differ.

## Complexity limits (measured by Sonar `java:S3776` and CI)
- Cognitive Complexity: 15 per method. Lines: 200 per file. ICP (CDD, 1 point per `if`/`else`/ternary/`switch`/loop/`try-catch` and per distinct project class referenced): 15 per file in a new project.
- Refactor first when a change would push a method or file over its limit: guard clauses, named predicates, `sealed` + `switch`, extract a class by responsibility (private methods do not lower ICP).
- Keep a cohesive file over the limit when splitting hurts readability, and state the reason in one line.

## Logging
- Use SLF4J parameterized messages: `log.info("order paid orderId={}", id)`; include an identifying field in every entry.
- `INFO` before and after external calls, `INFO` after state changes, `ERROR` for handled errors; pure domain functions stay silent.
- Mask secrets and personal data; log an exception where it is handled, or rethrow it without logging, never both.

## Conventions
- Validate input at the boundary (`jakarta.validation`); build queries with parameters; read secrets from configuration.
- Represent money as `BigDecimal` or a `Money` record; map exceptions to HTTP in one `@RestControllerAdvice`; place `@Transactional` on application services.
- Prefer `record` over Lombok `@Data`; use Lombok only where the project already does.

## Rules and skills
- Design: `.claude/rules/java-design.md`
- Functional core, Java 21 features and layers: `.claude/rules/java-functional.md`
- Tests and doubles: `.claude/rules/java-test.md`
- Review: skill `java-review` (`.claude/skills/java-review/SKILL.md`)
