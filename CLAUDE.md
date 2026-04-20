# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository. These rules are **mandatory** — follow them exactly as written.

## Build & Test Commands

```bash
# Build (no tests)
./mvnw package -DskipTests

# All tests (unit + integration + system) with coverage enforcement
./mvnw verify -pl test-component-service

# Unit tests only
./mvnw surefire:test -pl test-component-service -DexcludedGroups="integration-infra-persistence | integration-int-rest-api | system"

# Integration tests only
./mvnw surefire:test -pl test-component-service -Dgroups="integration-infra-persistence | integration-int-rest-api"

# System tests only
./mvnw surefire:test -pl test-component-service -Dgroups="system"

# Run a single test class
./mvnw surefire:test -pl test-component-service -Dtest=MainServiceTest

# Checkstyle
./mvnw checkstyle:checkstyle --batch-mode

# Local run (start docker compose first)
docker compose up -d
./mvnw spring-boot:run -pl test-component-service -Dspring-boot.run.profiles=local
```

## Architecture Rules

Java 25 (with `--enable-preview`), Spring Boot 4.x, Spring Cloud 2025.x.

Architecture design and used components must be aligned with Catenda Platform Primitives 
, stored in file `~/.claude/docs/platform-primitives.md` installed by [claude-primitives](https://github.com/catenda/claude-primitives) or available by [direct link](https://github.com/catenda/claude-primitives/blob/main/docs/platform-primitives.md).

### Modules

- **test-component-service** — main Spring Boot service (all production + test code)
- **test-component-contract** — Judge-d contract tests (disabled by default, enable with `-Dtest.contract.enabled=true`)
- **test-component-e2e** — E2E tests against running environment (disabled by default, enable with `-Dtest.e2e.enabled=true`)

### Strict Hexagonal Architecture (Ports & Adapters)

The service module under `no.catenda.authz` follows **strict** hexagonal architecture. Violating these layer rules is never acceptable.

#### Layers

| Layer | Package | Purpose | May depend on |
|---|---|---|---|
| **Domain** | `domain/` | Business logic, entities, aggregates, value objects, domain events, **port interfaces** | Only itself. Zero imports from `infrastructure/` or `interfaces/`. |
| **Infrastructure** | `infrastructure/` | Adapter implementations for ports (secondary/driven adapters): JPA repos (`persistence/`), HTTP clients (`rest/`), in-memory fallbacks (`inmemory/`), message publishers, cache, S3, filesystem | Domain (implements its ports) |
| **Interfaces** | `interfaces/` | Driving adapters (primary/inbound): REST controllers (`rest/`), security config, exception handlers, schedulers, message consumers, webhooks | Domain |

#### Mandatory Architecture Rules

1. **Domain is the core** — it defines port interfaces; infrastructure and interfaces implement or call them. Domain NEVER imports from infrastructure or interfaces.
2. **Dependency inversion** — all cross-layer dependencies point inward toward domain. Outer layers depend on domain abstractions (ports), never the reverse.
3. **Constructor injection only** — use constructor injection for all Spring beans. Never use `@Autowired` on fields or setters. Lombok's `@RequiredArgsConstructor` is preferred.
4. **No framework annotations in domain logic** — allowed exceptions: JPA/ORM mapping annotations on entities (`@Entity`, `@Id`, `@Column`, etc.) and `@Transactional` on domain services where transactional boundaries are a domain concern.
5. **Ports are interfaces in domain** — every external dependency the domain needs (persistence, messaging, external APIs) must be expressed as an interface in `domain/`. Infrastructure provides the implementation.
6. **One aggregate root per transaction** — each write operation should modify at most one aggregate. Cross-aggregate consistency uses domain events or eventual consistency.
7. **Rich domain model** — entities and value objects contain business logic methods that enforce invariants and express domain behavior. See [Forbidden Anti-Patterns](#forbidden-anti-patterns).

### Key Infrastructure Details

- **Database**: PostgreSQL via Spring Data JPA + Liquibase migrations (`db/db.changelog-master.xml`)
- **External APIs**: Feign clients (conditionally enabled via `infrastructure.rest.greeting-service.enabled`)
- **Security**: OAuth2 JWT resource server on all non-public endpoints
- **Actuator**: Runs on separate port 9090

---

## Naming & Ubiquitous Language

Use domain-driven naming that reflects the business language. Names must be precise and intention-revealing.

### Domain Layer Naming

| Concept | Pattern | Example |
|---|---|---|
| Aggregate root | Noun (the business concept) | `Order`, `Invoice`, `Project` |
| Entity | Noun | `OrderLine`, `Address` |
| Value object | Noun (immutable) | `Money`, `EmailAddress`, `DateRange` |
| Domain event | Past-tense verb phrase | `OrderPlaced`, `InvoiceApproved` |
| Domain port (outbound) | Noun describing capability | `OrderRepository`, `InvoiceNotifier`, `GreetingProvider` |
| Domain command/use-case | Verb phrase or noun | `PlaceOrder`, `ApproveInvoice` |

### Naming Rules

1. **No "Service" suffix in domain** — domain classes that orchestrate use cases should be named after the use case or the concept (e.g., `OrderFulfillment`, `InvoicingPolicy`), not `OrderService`. The suffix "Service" is only acceptable in infrastructure or interfaces layers for technical adapters.
2. **DTOs live outside domain** — request/response DTOs belong in `interfaces/rest/dto/`. Name them `*Request`, `*Response`, or `*Dto`.
3. **Port interfaces** — outbound ports in domain use capability names: `*Repository`, `*Provider`, `*Notifier`, `*Publisher`. Inbound ports (use cases) use verb-phrase names.
4. **Adapters** — infrastructure implementations may use `Jpa*`, `Http*`, `InMemory*` prefixes to clarify the technology: `JpaOrderRepository`, `HttpGreetingProvider`.
5. **Use ubiquitous language** — all class, method, and variable names must use terms from the business domain. Avoid technical jargon in domain code.

---

## Validation & Error Handling

### Domain Invariants

1. **Validate inside entities and value objects** — constructors and mutation methods must enforce all business invariants. An entity/VO must never exist in an invalid state.
2. **Value objects validate on creation** — use factory methods or constructors that reject invalid input immediately.
3. **Use sealed types for domain errors** — prefer `sealed interface`/`sealed class` hierarchies to represent business error outcomes (e.g., `sealed interface PlaceOrderResult permits OrderPlaced, InsufficientStock, CustomerSuspended`).
4. **Prefer Result/Either patterns over exceptions for business cases** — exceptions are for truly exceptional/unexpected situations (programming errors, infrastructure failures). Predictable business outcomes (validation failure, insufficient funds, entity not found for business reasons) should be expressed as sealed return types.
5. **Exceptions for infrastructure failures** — infrastructure adapters may throw runtime exceptions for connectivity issues, timeouts, etc. These bubble up and are handled by interface-layer exception handlers.
6. **Interface-layer exception handlers** — REST exception handlers in `interfaces/` translate domain errors and infrastructure exceptions to appropriate HTTP status codes. Keep this mapping in one place.

---

## Testing Rules

**Test-Driven Development (TDD) is the default implementation approach.** Always write failing tests first, then implement the minimum code to make them pass, then refactor.

### TDD Workflow (Mandatory)

For every new feature, bug fix, or behavior change:

1. **Write the test first** — use `/java-test-create` to auto-select the correct test type, or invoke specific ones like `/java-test-create-unit`, `/java-test-create-system` directly.
2. **Run the test — confirm it fails** (red).
3. **Write the minimum production code** to make the test pass (green).
4. **Refactor** — clean up both test and production code while keeping tests green.
5. **Repeat** for the next behavior.

Never write production code without a corresponding test. Never skip the red phase.

### Test Types & When to Use Them

Tests use JUnit 5+ tags for filtering. All test types are run by Surefire (not Failsafe).

| Type | Tag | Infrastructure | Parent Class | What to test |
|---|---|---|---|---|
| Unit | _(no tag)_ | Mockito mocks | None | Domain logic, aggregates, value objects, domain services, use cases |
| Integration — Persistence | `integration-infra-persistence` | Testcontainers Postgres | `IntegrationTestPersistenceTestParent` | Repository implementations, queries, migrations |
| Integration — REST interfaces | `integration-int-rest-api` | MockMvc + `@MockitoBean` | `ResourceIntegrationTestParent` | Controllers, request/response mapping, validation, security |
| Integration — REST clients | `integration-infra-rest` | WireMock on :8054 | `IntegrationTestInfraRestTestParent` | Feign/HTTP client adapters |
| System | `system` | Full app context + Testcontainers + WireMock on :8055 | `SystemTestParent` | End-to-end business flows through the full stack |

### Test Style Per Layer

- **Unit tests (domain)**: Test domain logic in isolation. Mock all ports. Assert behavior and state changes on aggregates/entities. Test every invariant, every branch, every edge case. These are the fastest and most numerous tests.
- **Integration tests (infrastructure)**: Test that adapters correctly implement port contracts. Use real infrastructure (Testcontainers, WireMock). Focus on serialization, queries, protocol correctness.
- **Integration tests (interfaces)**: Test request/response mapping, input validation, security constraints. Mock the domain (use `@MockitoBean` for domain ports/services). Verify HTTP status codes, error responses, content types.
- **System tests**: Test complete business flows. Use `TestApiClient.*` and `ExternalApiMock.*` wrappers — no raw RestAssured/WireMock DSL in test bodies. Focus on happy paths and critical failure paths.

### Test Conventions

- **Package-private** test classes and methods — never `public`
- **Naming**: `method__should_expectedBehaviour__when_context` (double underscore separators)
- **Ordering**: Negative/exception cases first, success cases last
- **Sections**: `// given` / `//and` / `// when/then` or `//given` / `//expect` comments in every test
- **`@Nested`**: Group tests when a method/endpoint has 3+ test cases (PascalCase class name)
- **`RandomTestUtil`**: Use for mandatory-but-irrelevant test data; hardcode only asserted values
- **`*TestFactory`**: `@UtilityClass` factories for domain entities using `RandomTestUtil`
- **`SharedContainers`**: Singleton Testcontainers started once per JVM via static initializer
- **System tests**: Use `TestApiClient.*` and `ExternalApiMock.*` wrappers — no raw RestAssured/WireMock DSL in test bodies

### Coverage Targets

- **JaCoCo enforced on `./mvnw verify`**: 80% line, 50% branch minimum (build fails otherwise).
- **Domain + application logic target**: >90% branch coverage. Domain logic must be exhaustively tested.
- **Excludes**: `*Application`, `*Config`, `*Configuration`, `*Properties`, and DTOs are excluded from coverage enforcement.

---

## Code Style & Quality

### Java Language Usage

1. **Java 25 with `--enable-preview`** — use modern Java features aggressively.
2. **Records for immutable data** — use `record` for value objects, DTOs, events, commands, and any data carrier that has no mutable state.
3. **Sealed types for closed hierarchies** — use `sealed interface`/`sealed class` + `permits` for domain results, error types, event hierarchies, and any type where the set of subtypes is known and fixed. Leverage exhaustive `switch` expressions (pattern matching) over the sealed hierarchy.
4. **Pattern matching** — use `instanceof` pattern matching and `switch` expressions with patterns. Avoid explicit casts.
5. **Immutability by default** — all fields `final` unless mutation is an explicit domain requirement. Prefer records and value objects. Use unmodifiable collections (`List.of()`, `Map.of()`, `Collections.unmodifiable*`).
6. **Small, focused classes** — each class has one reason to change (SRP). If a class exceeds ~200 lines, consider decomposing it. Methods should rarely exceed ~20 lines.
7. **No `null` for business absence** — use `Optional` as a return type to express that a result might be absent (e.g., `Optional<Order> findById(OrderId id)`). Never use `Optional` as a field, method parameter, or to represent a business domain concept (use explicit sealed types instead).

### Spring & Framework Conventions

1. **Constructor injection only** — via `@RequiredArgsConstructor` (Lombok) or explicit constructor. No field injection.
2. **Lombok**: Chain setters enabled (`setter.chain=true`), `@Generated` on generated code. Use `@RequiredArgsConstructor`, `@Getter`, `@Builder` as appropriate. Avoid `@Data` on domain entities (prefer explicit control over equals/hashCode).
3. **Checkstyle**: No static imports in production code (`AvoidStaticImport`), `DeclarationOrder` enforced. Static imports are **expected and required** in test code only.

### Clean Code Principles

1. **Intention-revealing names** — every class, method, variable, and parameter must clearly communicate its purpose.
2. **No dead code** — remove unused imports, methods, classes, and commented-out code. Do not leave `// TODO` without a linked ticket.
3. **DRY within reason** — extract duplication when the abstraction is clear and stable. Do not prematurely abstract.
4. **Composition over inheritance** — prefer composing behavior through ports and delegation. Use inheritance only for genuine "is-a" relationships or sealed hierarchies.
5. **Fail fast** — validate inputs at system boundaries and reject invalid state immediately.

---

## Implementation Workflow

When implementing any feature, bug fix, or change, follow this step-by-step workflow:

### 1. Clarify
- Understand the requirement fully. Ask questions if anything is ambiguous.
- Identify the affected aggregate(s), bounded context, and layers.
- Identify the domain language (ubiquitous language) for the new concept.

### 2. Domain Sketch
- Design the domain model changes first: aggregates, entities, value objects, events, ports.
- Define or update port interfaces in `domain/` as needed.
- Describe the expected behavior in plain language before writing code.

### 3. Failing Test (Red)
- Write the test(s) first, using `/java-test-create` skill other the specific skill for the test type (ex. `/java-test-create-unit` or `/java-test-create-system`).
- Run the test and confirm it **fails** with the expected assertion error (not a compilation error — the test must compile).
- For domain logic: write unit tests. For adapters: write integration tests. For flows: write system tests.

### 4. Implement (Green)
- Write the **minimum** production code to make the failing test pass.
- Stay inside the correct hexagonal layer. Do not leak infrastructure into domain.
- Do not add behavior that is not covered by a test.

### 5. Refactor
- Improve code structure, naming, and clarity while all tests remain green.
- Extract value objects, simplify conditionals, improve readability.
- Run the full relevant test suite to ensure nothing regressed.

### 6. Verify
- Run `./mvnw verify -pl test-component-service` to confirm all tests pass and coverage thresholds are met.
- Run `./mvnw checkstyle:checkstyle --batch-mode` to confirm code style compliance.

**Always show both tests and production code** when presenting changes. The test is as important as the implementation.

---

## Forbidden Anti-Patterns

The following patterns are **strictly forbidden**. If you detect them in existing code during a refactoring task, flag them. Never introduce them in new code.

| Anti-Pattern | Why it is forbidden | What to do instead |
|---|---|---|
| **Anemic domain model** | Entities with only getters/setters and no behavior violate DDD. Logic ends up in services, breaking encapsulation. | Put business logic methods on entities and aggregates. Entities enforce their own invariants. |
| **Logic in controllers** | Controllers should only translate HTTP to domain calls and back. Business rules in controllers are untestable and violate hexagonal layering. | Controllers delegate to domain services/use cases. All branching logic lives in domain. |
| **Transaction scripts** | Procedural "do step 1, step 2, step 3" services that treat entities as data bags. | Model behavior as domain methods on aggregates. Orchestrate via thin use-case services that delegate to domain objects. |
| **`Optional` for business domain absence** | Using `Optional` to represent a business concept (e.g., "an order might not have a discount") conflates technical absence with domain meaning. | Model business optionality explicitly: sealed types, nullable value objects with clear semantics, or dedicated domain types. `Optional` is fine as a query return type ("might not be found"). |
| **God classes** | Classes with too many responsibilities (>200 lines, >5 dependencies) are a sign of missing abstractions. | Decompose into focused classes. Extract value objects, domain events, and separate concerns. |
| **Field injection (`@Autowired` on fields)** | Hides dependencies, makes testing harder, allows mutable state. | Use constructor injection via `@RequiredArgsConstructor` or explicit constructor. |
| **Domain importing infrastructure** | Domain depending on JPA repositories, HTTP clients, or framework services breaks hexagonal architecture. | Domain defines port interfaces. Infrastructure implements them. Dependency always points inward. |
| **Catching exceptions for flow control** | Using try/catch for expected business outcomes is slow, unclear, and hard to reason about. | Use sealed result types or `Either`-style patterns for expected business outcomes. Reserve exceptions for unexpected failures. |

---

## Claude Skills

Use `/java-test-create` skill to auto-select the correct test type.
(provide by https://github.com/catenda/claude-primitives/ if not available). 

It should be available in `~/.claude/skills/...` thanks to being installed by [claude-primitives](https://github.com/catenda/claude-primitives).
If its not available propose installing it or using [direct link](https://github.com/catenda/claude-primitives/blob/main/skills/java-test-create/SKILL.md).

---

## Resources

- Catenda shared CLAUDE resources - Catenda Platform Primitives, useful skills and other: https://github.com/catenda/claude-primitives/
- Hexagonal Architecture: https://www.happycoders.eu/software-craftsmanship/hexagonal-architecture/
- Clean Architecture: https://www.oreilly.com/library/view/clean-architecture/9780134494272/
