# Quarkus

Check the Quarkus version in the build file; annotation packages below follow Quarkus 3.

## Structure
- Use constructor injection with `@ApplicationScoped` beans; leave `@Inject` on private fields out.
- Keep domain functions free of CDI and Quarkus imports; the application service wires them.
- Read configuration through `@ConfigMapping` interfaces, not scattered `@ConfigProperty` fields.
- Map persistence entities (Panache or JPA) to domain records at the boundary.

## HTTP and errors
- Map exceptions to responses in one place with `@ServerExceptionMapper` or an `ExceptionMapper`.
- Return `Result` values from use cases and translate them to HTTP in the resource.
- For blocking work in the REST layer, use `@RunOnVirtualThread` on Java 21 or later; keep reactive and blocking styles apart.

## Persistence (Oracle)
- Use bind parameters; paginate with `FETCH FIRST n ROWS ONLY` or Panache paging.
- Map `NUMBER` columns for money to `BigDecimal`.
- Change the schema through the migration tool the project uses (Flyway or Liquibase).
- Mark transaction boundaries with `@Transactional` on application service methods.

## Tests
- Test domain functions and use cases as plain JUnit tests; keep `@QuarkusTest` for wiring, resources and persistence.
- Replace a CDI bean in a `@QuarkusTest` with `@InjectMock` (the bean needs a normal scope such as `@ApplicationScoped`).
- Use Dev Services or Testcontainers for Oracle and messaging in `*IT` tests; use `@QuarkusIntegrationTest` for the packaged application.
