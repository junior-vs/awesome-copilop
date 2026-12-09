# MC/DC and Boundary Tests, Worked

Use MC/DC for a decision with three or more conditions; use boundary tests for every comparison.

## MC/DC: N conditions need N + 1 tests
Decision: `eligible = amount >= MIN_AMOUNT && (premium || verified)` with conditions A (`amount >= MIN_AMOUNT`), B (`premium`), C (`verified`).

| Test | A | B | C | Decision | Shows independence of |
|---|---|---|---|---|---|
| 1 | T | T | F | T | (baseline) |
| 2 | F | T | F | F | A (vs 1: only A changed) |
| 3 | T | F | F | F | B (vs 1: only B changed) |
| 4 | T | F | T | T | C (vs 3: only C changed) |

```java
@ParameterizedTest(name = "amount={0} premium={1} verified={2} -> {3}")
@CsvSource({
    "100.00, true,  false, true",    // 1 baseline
    "99.99,  true,  false, false",   // 2 A flips the decision
    "100.00, false, false, false",   // 3 B flips the decision
    "100.00, false, true,  true"     // 4 C flips the decision
})
void shouldDecideEligibilityByAmountAndCustomerStatus(BigDecimal amount, boolean premium, boolean verified, boolean expected) {
    assertEquals(expected, EligibilityRules.eligible(amount, premium, verified));
}
```

- Write the table first, then one row per test; name the condition each row proves.
- JaCoCo shows line and branch coverage only; the table in the test or the PR description is the MC/DC evidence.

## Boundary tests for each comparison
For `amount >= MIN_AMOUNT` with `MIN_AMOUNT = 100.00`:

| Input | Expected | Why |
|---|---|---|
| 99.99 | below | just below the limit |
| 100.00 | at | the limit itself |
| 100.01 | above | just above the limit |

For `>` the limit value flips to the other side, so keep all three rows for every operator. Add the type's edges where they matter: zero, negative, `null`, empty collection, maximum scale of `BigDecimal`.

## Sealed types and guards
- One test per variant of each sealed type consumed by a `switch`.
- One test per `when` guard in both outcomes: guard true and guard false.
