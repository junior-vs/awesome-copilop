@AGENTS.md

## Claude Code
- Load the `java-coding` skill before writing or changing Java code; run `/java-coding` when it was not loaded automatically.
- Use plan mode for changes that span more than one module or touch database migrations.
- Run the unit tests of the touched module after each logical change and fix failures before continuing.
- Run the `java-review` skill on the diff before opening a pull request; run it on a file or class to get ranked improvement suggestions before refactoring.
