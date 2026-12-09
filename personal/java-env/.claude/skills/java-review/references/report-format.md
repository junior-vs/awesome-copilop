# Report Formats

## Review mode
One line per finding: `[blocking|important|suggestion] File:line — rule. Fix: <one concrete change>.`
Close with the verdict (approve, approve with suggestions, request changes) and the count per severity.

## Improve mode
````markdown
# Java Improvement Report: <scope>
Evidence: <tests run and result> · <tools run> · <files read>

## Top wins
1. <one line, the best impact for the effort>
2. ...
3. ...

## Findings (ranked by impact for the effort)
### J1 [impact: high · effort: low] <Title> — `File.java:42-97`
- **Evidence:** <metric, file:line or tool result>
- **Why:** <principle: functional core, YAGNI, cohesion, ...>
- **Suggestion:** <description or a 3-6 line before/after snippet>
- **Trade-off:** <what it costs: more classes, migration risk, API change>
- **Safety net:** <existing tests that pin the behavior, or the characterization test to write first>

### J2 ...

## Left alone
- <thing considered and why it stays as it is>

## Next step
Nothing was changed. Reply with the IDs to apply (for example "apply J1, J3"), or ask for the remaining <n> findings.
````

- Keep each finding under ~10 lines; point to the playbook recipe instead of writing the full refactoring.
- Use `impact` for risk reduction or readability gain, and `effort` for files touched plus tests to write.
