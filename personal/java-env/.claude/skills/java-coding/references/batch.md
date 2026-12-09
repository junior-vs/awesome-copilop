# Batch Jobs (Spring Batch)

Use Spring Batch 5 or later: build jobs and steps with `JobBuilder` and `StepBuilder` (the `*BuilderFactory` classes are deprecated).

## Structure
- Process in chunks: reader → processor → writer, one transaction per chunk.
- Write the processor as a call to a pure domain function; keep I/O in the reader and the writer.
- Keep step beans stateless; carry state in the `ExecutionContext`.
- Read with a paging or cursor reader; keep the full dataset out of memory.
- Set the chunk size from measurement and keep it in configuration.

## Reliability
- Make every item idempotent: a restart, a retry or a reprocessed file must not repeat an effect (payment, charge, notification). Use an idempotency key persisted with the effect.
- Declare skip and retry policies explicitly, with the exception types and limits; send rejected items to a reject table or file with the reason.
- Make jobs restartable and parameterize them with `JobParameters` (run date, file id); reject a duplicate run of the same parameters.
- Validate input records at the reader boundary; keep one bad record from failing the chunk when the policy says skip.

## Observability
- Log job and step start and end with `JobExecution` and `StepExecution` ids, read, write, skip and rollback counts.
- Expose duration and counts as metrics.

## Tests
- Test the processor and the domain functions as plain JUnit tests.
- Test a step or a job with `@SpringBatchTest` and `JobLauncherTestUtils` against a real database (Testcontainers); cover the restart and the skip paths.
