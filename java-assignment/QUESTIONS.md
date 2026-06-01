# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
```txt
The codebase mixes three persistence approaches: Panache Active Record (Store, Product), Panache Repository (WarehouseRepository), and an in-memory static list (LocationGateway). If maintaining this long-term, I would standardize on the Repository pattern across the board. Active Record couples domain logic directly to persistence, which makes unit testing and domain-driven design harder. The LocationGateway static list is acceptable for prototyping or external system stubs, but in production it should either be backed by a read-only database table, a distributed cache, or an external REST client. Removing the mixed patterns reduces cognitive load, ensures consistent transaction boundaries, and makes it easier to enforce validation and auditing rules centrally.
```
----
2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
```txt
OpenAPI generation enforces contract-first development. It guarantees that client and server implementations stay in sync, automatically produces serialization/deserialization logic, and reduces boilerplate. The downside is that generated code can be verbose, rigid to extend, and sometimes clashes with framework idioms if not carefully configured. Manual implementation is highly flexible, aligns naturally with framework patterns (like Quarkus REST), and allows developers to structure controllers around business use cases rather than HTTP specs. My choice depends on the boundary: for external, public, or partner-facing APIs, I prefer OpenAPI generation to maintain strict contract compliance. For internal microservices or systems with rapid iteration cycles, manual implementation is usually more productive and easier to maintain.
```
----
3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
```txt
I would prioritize tests that protect core business invariants and data consistency. First, integration tests for the critical paths: Warehouse creation with validation, replacement with stock/capacity checks, and Store post-commit synchronization. These ensure the system behaves correctly under real transactional boundaries. Second, unit tests for pure business logic in the Use Cases. These run fast and catch rule violations early. I would skip deep UI tests, extensive negative path testing, and legacy mock verification initially. Coverage would be maintained by requiring tests for any new validation rule, and by running a fast feedback loop of unit + integration tests in CI. Over time, I would introduce contract tests for the OpenAPI boundary and mutation testing for the use case layer to ensure test quality remains high.
```