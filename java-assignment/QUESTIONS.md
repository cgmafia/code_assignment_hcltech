# Questions

Here we have 3 questions related to the code base for you to answer. It is not about right or wrong, but more about what's the reasoning behind your decisions.

1. In this code base, we have some different implementation strategies when it comes to database access layer and manipulation. If you would maintain this code base, would you refactor any of those? Why?

**Answer:**
Yes, I would standardize on the Repository pattern across the board. Currently, the codebase mixes Panache Active Record (Store, Product), Panache Repository (Warehouse), and an in-memory list (Location). While Active Record is fine for simple CRUD, it bleeds persistence concerns directly into the domain model, which violates the Single Responsibility Principle and makes pure unit testing difficult. For the `LocationGateway`, an in-memory list is an acceptable stub for an assignment, but in production, I would replace it with a read-only database table or a distributed cache (like Redis) to allow dynamic updates without requiring a code redeployment.

2. When it comes to API spec and endpoints handlers, we have an Open API yaml file for the `Warehouse` API from which we generate code, but for the other endpoints - `Product` and `Store` - we just coded directly everything. What would be your thoughts about what are the pros and cons of each approach and what would be your choice?

**Answer:**
This hybrid approach is actually a common and pragmatic real-world compromise. Contract-first (OpenAPI) is my default for external, public, or partner-facing APIs (like the complex Warehouse API) because it prevents integration drift, serves as living documentation, and can auto-generate client SDKs. However, for internal microservices or simple CRUD endpoints (like Product/Store), manual JAX-RS controllers are significantly faster to write, more flexible to refactor, and avoid the overhead and rigidity of code generation. I would keep this split: strict contracts for complex boundaries, manual code for internal simplicity.

3. Given the need to balance thorough testing with time and resource constraints, how would you prioritize and implement tests for this project? Which types of tests would you focus on, and how would you ensure test coverage remains effective over time?

**Answer:**
I strictly follow the testing pyramid. First, I write fast, isolated unit tests for the domain layer (Use Cases) using Mockito to validate business rules and edge cases without spinning up the framework. Second, I write a smaller set of end-to-end integration tests (`@QuarkusIntegrationTest`) for the REST boundaries and transactional behavior. Crucially, I avoid mocking the database in integration tests; instead, I rely on Quarkus Dev Services (Testcontainers) to spin up a real PostgreSQL instance. This catches real SQL dialect issues, constraint violations, and transaction rollback behaviors that mocks completely miss. Over time, I enforce coverage by requiring tests for any new validation rule and running this suite in CI on every PR.