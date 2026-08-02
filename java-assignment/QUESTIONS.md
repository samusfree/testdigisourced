# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
The codebase mixes two Panache strategies:

- Active Record: Store and Product extend PanacheEntity and are used directly
  (Store.findById, store.persist()). The entity is both the domain object and
  the persistence object.
- Repository + ports: Warehouse uses a WarehouseRepository that implements
  PanacheRepository<DbWarehouse> behind a domain port (WarehouseStore), with a
  separate domain model (Warehouse) and persistence entity (DbWarehouse).

Would I refactor? For a system with real domain logic, yes: I'd converge on the
repository-behind-a-port approach, which is the direction I took for Warehouse.
Reasons:

- Testability. With a port I can unit-test the use cases against an in-memory
  fake with no database and no Quarkus boot. That is exactly what the warehouse
  use-case tests do (InMemoryWarehouseStore), and they run in milliseconds.
- Separation of concerns. The domain stays free of JPA/Quarkus. Persistence
  details (audit timestamps via @PrePersist/@PreUpdate, indexes, the enum
  mapping) live in DbWarehouse; business rules live in the use cases. Swapping
  the persistence technology would not touch the domain.
- Explicit boundaries. The port makes the domain's needs explicit and small.

The cost is real: the repository approach adds mapping boilerplate
(DbWarehouse <-> Warehouse). So I would NOT blindly convert everything. Active
Record is perfectly fine for thin CRUD entities with little behaviour (Product
is a good example) - it is less code and faster to write.

My rule of thumb: Active Record for simple CRUD with no invariants; repository +
ports where there is meaningful domain logic or where testability of that logic
matters. Above all I value consistency - three ways of doing persistence in one
service is a maintenance tax. For a growing codebase I would standardise on the
repository pattern so there is a single mental model, accepting the extra
mapping as the price of the decoupling.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
Warehouse and Fulfillment are contract-first (the OpenAPI yaml generates the
interfaces and beans, which WarehouseResourceImpl / FulfillmentResourceImpl
implement). Product and Store are code-first (JAX-RS annotations written by hand).

Contract-first
  Pros:
  - The spec is the single source of truth and is always in sync with the code
    (the generated interface won't compile if the impl diverges).
  - Clients can be generated in any language from the same yaml; frontend or
    partner teams can start against the contract before the backend exists.
  - Forces deliberate API design and makes breaking changes loud.
  Cons:
  - Extra tooling and build step; generated-sources setup (the IDE "mark as
    generated sources" gotcha noted in the README).
  - More ceremony for small internal endpoints.
  - Generated beans are anemic DTOs, so you write mapping code (bean <-> domain),
    and some behaviours (e.g. returning 201, exposing readOnly fields) need
    extra handling. In this task I added the status/audit fields as readOnly and
    used a response filter to honour the 201 contract because the routing lives
    on the generated interface.

Code-first
  Pros:
  - Fast, no tooling, full control, ideal for small/internal endpoints.
  Cons:
  - The spec drifts or is absent unless you actively maintain it.
  - No automatic client generation; consumers must read the code.
  - Easier to leak internals or change the contract by accident.

My choice: contract-first for public, shared, or multi-consumer APIs, where the
spec-as-contract and client generation pay for the extra ceremony; code-first is
acceptable for small internal endpoints. The remaining smell is inconsistency -
Warehouse and Fulfillment are contract-first while Product and Store are
code-first in the same service. I would standardise: ideally contract-first
across the board (Product and Store next), or at minimum emit an OpenAPI document
for the code-first endpoints too (Quarkus SmallRye OpenAPI can generate one from
the JAX-RS annotations) so everything is documented uniformly.
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt
I prioritise by risk and cost using the test pyramid:

1. Fast unit tests on the domain / use cases (the bulk). This is where the
   business rules and money-losing bugs live, and they are the cheapest and most
   stable tests. I covered every validation branch of create/replace/archive
   with mocked ports and no database (InMemoryWarehouseStore), so they run in
   milliseconds and are deterministic.

2. Focused integration tests at the boundaries. A smaller number of @QuarkusTest
   endpoint tests (backed by Dev Services PostgreSQL) verify the wiring that
   unit tests cannot: JSON serialization, HTTP status mapping (400/404/409/201),
   validation, and transactional behaviour. I added these for the Warehouse and
   Store endpoints, covering the happy paths plus the key error codes.

3. A few end-to-end / @QuarkusIntegrationTest against the packaged app for smoke
   coverage.

Under time pressure the order is: cover the rules with cheap unit tests first,
then one integration test per endpoint for the happy path plus the most likely
error, then edge cases (e.g. the distinct-count limits and concurrency in the
bonus feature).

Keeping coverage effective over time:
- Run the tests in CI on every PR; treat them as the executable specification.
- Test behaviour, not implementation, so refactors don't break tests needlessly.
- Keep unit tests free of I/O and wall-clock time using standard Java `java.time.Clock` (`Clock.systemUTC()` in production, `Clock.fixed(...)` in tests), so time-dependent behaviour is deterministic in tests.
- Add a regression test with every bug fix.

In our implementation:
- All domain operations (`Create`, `Delete`, `Get`, `List`) are defined as Hexagonal operation ports (`CreateFulfillmentOperation`, etc.).
- Concurrency testing (`FulfillmentConcurrencyTest`) uses multi-threaded CountDownLatch execution to verify that pessimistic aggregate-root locking (`PESSIMISTIC_WRITE`) serializes competing requests and strictly enforces distinct-count limits without race conditions.
- Contract-first OpenAPI development ensures controllers implement auto-generated OpenAPI interfaces (`com.warehouse.api.FulfillmentResource`) and DTO beans (`CreateFulfillmentRequest`, `FulfillmentResponse`).
```
