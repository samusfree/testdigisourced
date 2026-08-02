# Questions

Here we have 3 questions related to the codebase for you to answer. It is not about right or wrong, but more about the reasoning behind your decisions.

1. In this codebase, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this codebase, would you refactor any of those? Why?

**Answer:**
```txt
The codebase currently mixes two Panache strategies:

- Active Record Pattern: Store and Product extend PanacheEntity and are used directly
  (e.g., Store.findById(), store.persist()). The entity acts as both the domain model
  and the persistence object.
- Repository Pattern with Domain Ports: Warehouse uses a WarehouseRepository implementing
  PanacheRepository<DbWarehouse> behind a domain port (WarehouseStore), keeping the
  domain model (Warehouse) decoupled from the database entity (DbWarehouse).

Would I refactor? In enterprise Java microservice development, mixing persistence 
strategies within the same service increases cognitive load and degrades maintainability. 
I would refactor the application to standardize on the Repository + Domain Port approach 
(the architecture implemented for Warehouse and Fulfillment).

Key Reasons:
- Testability: Domain use cases can be unit-tested using fast in-memory test doubles 
  (like InMemoryWarehouseStore) without booting Quarkus or connecting to a database. 
  These tests execute in milliseconds.
- Separation of Concerns: Business logic stays pure, clean, and framework-agnostic. 
  Persistence details (audit timestamps via @PrePersist/@PreUpdate, DB indexes, status enums) 
  stay isolated inside DbWarehouse.
- Clean Architecture Boundaries: The domain port explicitly defines the persistence contracts 
  required by the core business logic.

Trade-off Consideration:
The repository pattern requires object mapping between domain models and database entities 
(DbWarehouse <-> Warehouse). For thin CRUD entities with no business invariants (such as Product), 
Active Record is acceptable as a lightweight option. However, for a growing domain, standardizing 
on the Repository pattern provides a unified mental model and ensures long-term architectural stability.
```
----
2. When it comes to API spec and endpoint handlers, we have an OpenAPI YAML file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
In our codebase:
- Warehouse and Fulfillment follow a Contract-First approach: the OpenAPI spec generates 
  the server interfaces and DTOs, which controllers implement (WarehouseResourceImpl and 
  FulfillmentResourceImpl).
- Product and Store follow a Code-First approach: JAX-RS endpoint handlers are written directly by hand.

Contract-First Approach:
  Pros:
  - Single Source of Truth: The OpenAPI specification is always synchronized with implementation code 
    (compilation fails if controller method signatures diverge).
  - Parallel Development: In large-scale enterprise and e-commerce systems, Contract-First allows 
    frontend, mobile, and third-party integration teams to build against mock endpoints generated 
    from the spec while backend implementation is underway.
  - API Stability: Discourages accidental breaking changes and forces deliberate design upfront.
  Cons:
  - Requires build tooling setup (e.g., configuring generated sources in the build pipeline).
  - DTO Mapping: Generated models are pure DTOs, requiring explicit mapping to domain models. 
    Specific HTTP concerns (like setting 201 Created or marking read-only fields) require response filters 
    or configuration when implementing generated interfaces.

Code-First Approach:
  Pros:
  - Fast initial development with less build ceremony. Ideal for small or internal utility APIs.
  Cons:
  - Risk of Documentation Drift: The spec can easily become outdated unless actively maintained.
  - Manual Client Integration: External consumers cannot easily auto-generate API clients.

My Choice:
I choose Contract-First for core domain and multi-consumer APIs (such as Warehouse and Fulfillment) 
where client alignment and strict API contracts are critical. To maintain architectural consistency 
across the project, I would standardise on Contract-First across all endpoints, or use SmallRye OpenAPI 
to automatically generate a unified OpenAPI specification for code-first endpoints.
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt
When establishing automated testing strategies (with JUnit, Spock, WireMock, and TestContainers), 
I prioritize testing using the classic Test Pyramid strategy based on feedback speed, cost, and risk:

1. Fast Unit Tests on Domain Use Cases (Bulk of the Suite):
   Business rules and validation logic are tested directly using domain ports and in-memory fakes 
   (e.g., InMemoryFulfillmentStore). These tests run in milliseconds without I/O or framework startup overhead.

2. Focused Integration Tests on REST Endpoints (@QuarkusTest):
   A targeted suite of endpoint tests using Dev Services PostgreSQL verifies JSON serialization, HTTP status code 
   mapping (400, 404, 409, 201), validation handling, and transactional database behavior.

3. Packaging & Container Smoke Tests (@QuarkusIntegrationTest):
   A lightweight suite executed via maven-failsafe-plugin verifies the final application package 
   against a live container environment.

Maintaining Effective Coverage Over Time:
- CI/CD Automation: Execute the test suite automatically on every pull request (via GitHub Actions / GitLab CI/CD).
- Behavior-Driven Assertions: Test business outcomes rather than internal implementation details.
- Deterministic Time: Inject standard Java `java.time.Clock` (`Clock.systemUTC()` in production, `Clock.fixed(...)` in tests) 
  so time-dependent logic remains completely deterministic.
- Regression Coverage: Add a dedicated unit or endpoint test for every bug fix.

In Our Implementation:
- All domain operations (`Create`, `Delete`, `Get`, `List`) implement Hexagonal operation ports (`CreateFulfillmentOperation`, etc.).
- Concurrency Protection: `FulfillmentConcurrencyTest` uses multi-threaded execution (`CountDownLatch` + `ExecutorService`) to verify 
  that pessimistic locking (`PESSIMISTIC_WRITE`) serializes competing requests and strictly enforces distinct-count limits under load.
- OpenAPI Contract Verification: Controllers strictly implement auto-generated OpenAPI server interfaces (`com.warehouse.api.FulfillmentResource`) 
  and DTO models (`CreateFulfillmentRequest`, `FulfillmentResponse`).
```
