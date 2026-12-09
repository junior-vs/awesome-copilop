---
name: java-review
description: Use when asked to review, audit or improve existing Java code: pull request or diff review, code smells, refactoring opportunities, modernization to Java 21, test gaps. Reports ranked findings with evidence and trade-offs; changes no code until the user picks what to apply.
---

# Java Review and Improvement

Read-only by default. Report what is wrong or improvable, why, and what it costs to fix; apply changes only after the user chooses.

## Pick the mode

| Request | Mode | Output |
| --- | --- | --- |
| A diff, branch or pull request ("review this PR") | **Review** | Gate: findings by severity and a verdict |
| A file, class, package or module ("how can I improve this?") | **Improve** | Ranked improvement report |

When the request is ambiguous, use Improve.

## Rules

- Ground each finding in evidence: a `file:line`, a measured metric, or a tool result. Mark estimated numbers with `~`.
- Report only what a linter, the compiler or CI does not already catch.
- Report the 7 findings with the best impact for the effort; say how many more were left out.
- Explain each finding with its principle and its trade-off, so the reader learns the reason.
- List what you considered and decided to leave alone, so the code does not churn for style.
- Follow project conventions found in the code over these rules, and say so.

## Procedure

1. **Scope.** Identify the code under review and its tests; confirm the build tool and framework.
2. **Evidence.** Run what is cheap and available: unit tests of the module, the project's static analysis (Sonar report, SpotBugs, ArchUnit tests), coverage report, and the scripts `.claude/skills/java-coding/scripts/check-domain-imports.sh` and `check-file-size.sh`. Count nesting for the touched methods (`.claude/skills/java-coding/references/complexity-scoring.md`).
3. **Analyze** with `references/checklist.md` (Review: severity checklist; Improve: the six lenses).
4. **Write the report** in the format of `references/report-format.md`; `references/example-report.md` shows a filled one.
5. **Offer the next step:** in Review, the verdict; in Improve, a menu of finding IDs to apply.

## Applying findings (only after the user picks IDs)

1. Load the `java-coding` skill and follow its workflow.
2. When the code has no test that pins its current behavior, write characterization tests first and run them green.
3. Apply one finding at a time as a small, reviewable step; use `references/refactoring-playbook.md` for the recipe and `.claude/skills/java-coding/examples/` for the target shape.
4. Run the module's tests after each step; stop and report when one fails.
5. Report before and after for each finding: metric, tests run, behavior unchanged.

## Files

- `references/checklist.md`: severity checklist (Review) and six lenses (Improve).
- `references/report-format.md`: output formats for both modes.
- `references/example-report.md`: a filled Improve report.
- `references/refactoring-playbook.md`: symptom → move → trade-off → test first.
