---
description: 'Java 21 tests: integrated-first strategy, coverage and MC/DC, structure, determinism, fakes before mocks, Mockito rules, assertion basics'
paths:
  - "**/*Test.java"
  - "**/*IT.java"
  - "**/*Steps.java"
  - "**/*StepDefs.java"
applyTo: '**/*Test.java, **/*IT.java, **/*Steps.java, **/*StepDefs.java'
trigger: glob
globs: '**/*Test.java, **/*IT.java, **/*Steps.java, **/*StepDefs.java'
---

# Java 21 Tests

## Strategy

- Write the most integrated test that runs within the suite's time limit.
- Test pure functions, value objects and domain rules by direct call, without doubles (`*Test`).
- Test application services with real collaborators; replace a slow or costly resource with a fake first, then a mock.
- Test adapters (repository, HTTP client, messaging) against real technology with Testcontainers (`*IT`).
- Start a Spring context only for logic that needs it.
- For a bug fix, write the failing regression test first; each changed behavior has a test that fails without the change.

## Coverage and techniques

- Target 90% coverage, enforced by the build (JaCoCo `check`); assert on the decision paths.
- Cover every subtype of each `sealed` type consumed by a `switch`, and every `when` guard.
- MC/DC for a decision with three or more conditions: one test per condition, flipping only that condition.
- Boundary tests at the limit, just below and just above each comparison.
- Property-based tests (jqwik) only where the project already uses it.

## Structure

- Arrange / Act / Assert separated by blank lines; one behavior per test.
- Name by behavior: `shouldRejectPaymentWhenOrderIsCanceled`; classes `<Class>Test` or `<Class>IT`; group with `@Nested`.
- Build data with builders or object mothers (`canceledOrder()`); vary one field with `with` methods; use text blocks for JSON fixtures.
- Use `@ParameterizedTest` (`@MethodSource` returning `Stream<Arguments>`) for one behavior with many inputs; keep conditionals and loops out of tests.
- Assert on return values, state changes and messages to collaborators, never on private methods or call order.

```java
@Test
void shouldRejectPaymentWhenOrderIsCanceled() {
    var result = OrderRules.pay(canceledOrder(), "tx-1", NOW);

    assertEquals(new Result.Err<>(new OrderError.Canceled()), result);
}
```

## Determinism

- Inject `Clock.fixed(...)`; use Awaitility for async, `@TempDir` for files, fixed seeds for random data.
- Keep tests independent of order and shared mutable state; link every `@Disabled` to an issue.

## Doubles (Mockito 5)

- Default to the real collaborator; use a fake when behavior is shared or stateful; use a mock to force an error or verify a side effect.
- Mock ports at the boundary only. Create real records, DTOs, entities and collections; wrap third-party clients in your own adapter.
- Use `@ExtendWith(MockitoExtension.class)`, build the class under test in `@BeforeEach`, keep strict stubs (remove unused stubs), `@MockitoBean` in Spring tests.
- Verify commands (`save`, `publish`); assert on results for queries; inspect arguments with `ArgumentCaptor`.
- Use `verifyNoMoreInteractions` and `InOrder` only when they are the behavior; extract a collaborator in place of `spy` or `mockStatic`.
- More than three mocks in one test means the class has too many responsibilities.

## Assertions

- JUnit 5 (or the project's library): `expected` first, `actual` second, `assertAll` for properties of one result.
- Use `assertThrows` and assert on the returned exception; `assertInstanceOf` for types; `assertEquals(42, x)` over `assertTrue(x == 42)`.
- Give every test an assertion on the value, not only `assertNotNull`.
