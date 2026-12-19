# AGENTS.md

> Fill the `<...>` placeholders and delete what does not apply. Read by Claude Code (via `CLAUDE.md`), GitHub Copilot and Antigravity.

## Stack
- Java 21 (`--release 21`, no preview features); modules compiled with Java 25 are listed here: `<modules or none>`.
- Framework: `<Quarkus | Spring Boot | Spring Batch 5 or 6 (the APIs differ)>`, build with `<Maven | Gradle>`.
- Tests: JUnit 5, Mockito 5, `<AssertJ | JUnit assertions>`, Testcontainers for adapters.
- Packages: `<root.package>` with `domain` (pure rules), `application` (use cases), `infrastructure` (adapters, persistence), `web` (resources/controllers).

## Commands (non-interactive only)
| Task | Maven | Gradle |
|---|---|---|
| Unit tests | `mvn -B test` | `./gradlew test --console=plain` |
| Full build + integration tests | `mvn -B verify` | `./gradlew check --console=plain` |
| Format | `mvn -B spotless:apply` | `./gradlew spotlessApply` |

- Run the unit tests of the touched module before declaring a task done; run the full build before a pull request.
- Leave long-running processes (`quarkus:dev`, `spring-boot:run`, `bootRun`) to the user.

## Boundaries
- Leave `.env*`, configuration files with credentials, `.git/` and generated sources untouched.
- Ask before adding a dependency, deleting a file or editing an applied database migration (add a new one).
- Keep changes surgical: touch only what the task needs; format with the project formatter.
- Project conventions found in the code override the skill's rules; say so when they differ.

## Non-negotiable rules
- Domain code imports no infrastructure; business rules are pure `static` functions that do not mutate their arguments.
- Expected business errors return `Result`; exceptions are for unexpected failures.
- Every behavior change has a test that fails without the change.
- Money is `BigDecimal`; time arrives as `Instant` or `Clock`; secrets stay out of code and logs; queries use bind parameters.
- Cognitive Complexity stays at 15 per method and 200 lines per file.

## Skills
- When writing, changing, testing or debugging Java code, load the `java-coding` skill first (`/java-coding`): `.claude/skills/java-coding/`.
- To review a diff or pull request, audit a file, class or package, or get improvement suggestions, use the `java-review` skill (`/java-review`): `.claude/skills/java-review/`. It reports findings and changes nothing until you choose what to apply.
