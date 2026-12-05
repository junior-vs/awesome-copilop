@AGENTS.md

## Claude Code
- Use plan mode for changes that span more than one module or touch database migrations.
- Read a neighboring `.java` (or test) file before creating a new class: path-scoped rules in `.claude/rules/` load when Claude reads matching files.
- Run the unit tests of the touched module after each logical change and fix failures before continuing.
- Run the `java-review` skill on the diff before opening a pull request.
