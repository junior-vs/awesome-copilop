# Java Tests

**Reading.** A test is worth what it lets you change without fear. Confidence grows with closeness to production, so write the most integrated test that fits the suite's time budget, and keep pure rules testable by direct call. Examples: `examples/tests/`. Framework-specific annotations live in `quarkus.md` and `batch.md`.

## 1. Strategy: most integrated within the time budget
| Target | Test | Suffix |
|---|---|---|
| Pure functions, value objects, domain rules | Direct call, no doubles | `*Test` |
| Application services, use cases | Real collaborators; fake or mock for slow resources | `*Test` |
| Adapters (repository, HTTP client, messaging, database), full flows | Real technology with Testcontainers | `*IT` |

- Start the framework container only for logic that needs it.
- For a bug fix, write the failing regression test first; each changed behavior has a test that fails without the change.
- Check: a refactoring that keeps behavior breaks no test; a behavior change breaks at least one.
- Trade-off: when a test slows the build, reduce its integration depth (a fake instead of a container) and keep its assertions; never trade assertions for speed.

## 2. Real collaborator, fake, then mock
**Reading.** Each step down costs fidelity: prefer the real collaborator; use a fake (a working lightweight implementation) when many tests share the behavior or the interaction is stateful; use a mock only to force an error or to verify that a side effect was requested.
```java
// Fake: real behavior, shared by many tests (examples/functional-core/.../InMemoryOrderRepository.java)
repository.save(anOrder(1L, new OrderStatus.Created(NOW)));
var result = service.pay(1L, "tx-1");
assertEquals(ok.value(), repository.findById(1L).orElseThrow());

// Mock: only to force a failure the fake cannot produce
when(failing.findById(1L)).thenThrow(new IllegalStateException("db down"));
```
- Mock ports at the boundary only (repositories, gateways, publishers, external clients). Create real records, DTOs, entities, collections, `String` and `Optional`.
- Wrap third-party clients in your own adapter, mock the adapter, and cover the adapter with an integration test.
- Check: no `mock(Order.class)`; no mock of the class under test; more than three mocks in one test is a signal that the class has too many responsibilities.
- Trade-off: a fake is code you maintain; it pays off from the third test that uses it.

## 3. Coverage and techniques
- Target 90% coverage, enforced by the build (JaCoCo `check`); coverage counts only when tests assert on the decision paths.
- Cover every subtype of each `sealed` type consumed by a `switch`, and every `when` guard.
- MC/DC for a decision with three or more conditions; boundary tests for each comparison. Worked tables: `references/mcdc-and-boundaries.md`.
- Property-based tests (jqwik) only where the project already uses it.
- Check: a mutation that changes behavior (flip a `>=`, drop a condition) fails a test.

## 4. Structure and naming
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

## 5. Determinism
```java
// Bad: depends on the wall clock and on timing
var order = service.create();
Thread.sleep(1000);
assertTrue(order.createdAt().isBefore(Instant.now()));

// Good: fixed clock, no waiting
var service = new OrderService(repository, Clock.fixed(NOW, ZoneOffset.UTC));
assertEquals(NOW, service.create().createdAt());
```
- Inject `Clock.fixed(...)`; use Awaitility for async conditions, `@TempDir` for files, fixed seeds for random data.
- Keep tests independent of order and of shared mutable state; link every `@Disabled` to an issue.
- Trade-off: injecting the clock widens constructors; the alternative is a flaky suite.

## 6. Mockito 5
- Use `@ExtendWith(MockitoExtension.class)`, build the class under test in `@BeforeEach`, keep strict stubs and remove unused stubs instead of `lenient()`.
- Stub only what the scenario needs: `thenReturn` for values, `thenThrow` for failures, `thenAnswer` to echo arguments, `doThrow(...).when(mock)` for `void`.
- Use matchers for all arguments of a call or for none (`eq()` wraps raw values).
- Verify commands (`save`, `publish`); assert on results for queries; inspect arguments with `ArgumentCaptor`.
```java
// Bad: verifies a query and couples the test to the implementation
verify(repository, times(1)).findById(1L);
verifyNoMoreInteractions(repository);

// Good: assert on the outcome and verify only the command
verify(repository).save(saved.capture());
assertInstanceOf(OrderStatus.Paid.class, saved.getValue().status());
```
- Use `verifyNoMoreInteractions` and `InOrder` only when extra calls or order are the defect; extract a collaborator in place of `spy` or `mockStatic`.
- Trade-off: strict stubs fail on dead setup, which keeps tests honest at the cost of occasional cleanups.

## 7. Assertions
- JUnit 5 (or the project's library): `expected` first, `actual` second, `assertAll` for properties of one result.
- Use `assertThrows` and assert on the returned exception; `assertInstanceOf` for types; `assertEquals(42, x)` over `assertTrue(x == 42)`, so the failure shows both values.
- Give every test an assertion on the value, not only `assertNotNull`.
