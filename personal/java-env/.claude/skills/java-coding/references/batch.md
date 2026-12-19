# Batch Jobs (Spring Batch)

**Reading.** A batch job processes many items with nobody watching, so the properties that matter most are that a rerun does no harm (idempotency), that a failure is restartable and visible, and that the rules stay testable. Keep the item rule a pure domain function and the effects in the reader and the writer. The snippets are reference shapes and were not compiled here.

## 1. Check the Spring Batch version first
Spring Batch 6 removed deprecated APIs and reshaped the chunk model. Read the version in the build file and follow its migration guide; do not mix the two styles.

| Topic | 5.x | 6.x |
|---|---|---|
| Chunk step | `chunk(n, transactionManager)` | `chunk(n).transactionManager(transactionManager)` |
| Builder factories (`JobBuilderFactory`, `StepBuilderFactory`) | Deprecated; use `JobBuilder`/`StepBuilder` | Removed |
| Skip and retry | Spring Retry based chains on the step builder | New model on Spring Framework 7 retry; the old chains have no drop-in replacement |
| Package names | `org.springframework.batch.core.*`, `...batch.item.*` | Reorganized (for example `...core.step.Step`, `...batch.infrastructure.item.*`) |
| Infrastructure | JDBC metadata by default | Resourceless by default; `JobRepository` extends `JobExplorer` |

## 2. Structure
- Process in chunks: reader → processor → writer, one transaction per chunk.
- Write the processor as a call to a pure domain function; keep I/O in the reader and the writer.
- Keep step beans stateless; carry state in the `ExecutionContext`.
- Read with a paging or cursor reader so the full dataset stays out of memory; set the chunk size from measurement and keep it in configuration.
```java
public final class PayOrdersProcessor implements ItemProcessor<Order, Order> {
    private final Clock clock;

    public PayOrdersProcessor(Clock clock) { this.clock = clock; }

    @Override
    public Order process(Order order) {
        return switch (OrderRules.pay(order, transactionIdFor(order), clock.instant())) {
            case Result.Ok<Order, OrderError>(var paid) -> paid;
            case Result.Err<Order, OrderError> rejected -> null;   // null filters the item; a listener records the reject
        };
    }
}
```
- Trade-off: a pure processor cannot call a service; fetch reference data in the reader (or a cache loaded per step) and pass it in.

## 3. Reliability
**Reading.** A restart, a retry or a reprocessed file must not repeat an effect such as a payment, a charge or a notification.
- Persist an idempotency key with each effect and make the write ignore a key that already exists:
```sql
MERGE INTO payment p
USING (SELECT :orderId AS order_id FROM dual) s
ON (p.order_id = s.order_id)
WHEN NOT MATCHED THEN INSERT (order_id, transaction_id, paid_at)
VALUES (:orderId, :transactionId, :paidAt)
```
- Declare skip and retry policies explicitly, with the exception types and the limits, using the builder of your version; send rejected items to a reject table or file with the reason.
- Make jobs restartable and parameterize them with `JobParameters` (run date, file id); reject a duplicate run of the same parameters.
- Validate input records at the reader boundary; keep one bad record from failing the chunk when the policy says skip.
- Check: running the same job twice with the same input leaves the data identical to running it once; a crash mid-chunk and a restart produce no duplicate effect.
- Trade-off: idempotency keys and reject tables add schema and code; for money movements they are not optional.

## 4. Observability
- Log job and step start and end with the `JobExecution` and `StepExecution` ids and the read, write, skip and rollback counts.
- Expose duration and counts as metrics.
- Check: after a run, read + skipped = written + filtered, and the numbers appear in the log and the metrics.

## 5. Tests
- Test the processor and the domain functions as plain JUnit tests.
- Test a step or a job with the Spring Batch test support (`@SpringBatchTest`, `JobLauncherTestUtils`; check the testing guide of your version) against a real database with Testcontainers; cover the restart and the skip paths.
- Use `@MockitoBean` (Spring Framework 6.2 and later) in place of `@MockBean` when a bean must be replaced.
