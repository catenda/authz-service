# authz-service Contract Tests

Contract tests for authz-service domain using [Judge-d](https://github.com/HLTech/judge-d).

Judge-d validates API compatibility between services server-side by comparing
provider capabilities (OpenAPI spec) against consumer expectations (Pact JSON).

## How it works

1. **Provider** publishes its **capabilities** — the OpenAPI specification extracted from the running application
2. **Consumer** publishes its **expectations** — Pact JSON files describing what it expects from external APIs
3. **Judge-d server** validates compatibility by comparing expectations against capabilities

No pact replay or local provider verification is needed — Judge-d handles validation centrally.

## Structure

- **Provider tests** (`contract/provider/`) — start the application context, extract the OpenAPI spec from `/v3/api-docs`, and publish it to Judge-d as capabilities.
  Infrastructure setup (Spring Boot, Testcontainers, WireMock) is managed by `ProviderContractTestParent`.
- **Consumer tests** (`contract/consumer/`) — read expectation files from the `expectations/` directory and publish them to Judge-d.
  These are lightweight — no Spring context, no database.
- **`JudgeDClient`** (`contract/JudgeDClient.java`) — shared HTTP client for communicating with the Judge-d REST API.

### Expectation files

The `src/test/resources/expectations/` directory contains Pact JSON files describing what authz-service-service expects from its external providers.
Each file is named after the provider (e.g. `greeting-service.json`).

These files are **manually maintained** and represent the contract this service depends on.
When adding a new external dependency, create a new expectation file for it.

## Local Execution

<b>Prerequisites</b>
1. Run all maven commands from the parent module with `-pl authz-service-contract -am` option (`-am` builds required dependencies).
2. <b>Contract tests are disabled by default</b> to avoid running during standard `mvn test`.
   To enable them set `-Dtest.contract.enabled=true`.
3. A running **Judge-d server** is required. Start it locally via docker-compose from the parent folder:
   ```
   docker compose up judge-d
   ```
   This starts Judge-d on `http://localhost:8090`.

<b>Execution</b>
* All contract tests: `mvn test -pl authz-service-contract -am -Dtest.contract.enabled=true`
* IntelliJ IDEA: use the pre-configured `Contract tests - local` run configuration.

### Configuration

| Property | Env variable | Default | Description |
|---|---|---|---|
| `judge-d.base-url` | `JUDGE_D_BASE_URL` | `http://localhost:8090` | Judge-d server URL |
| `judge-d.service-version` | `JUDGE_D_SERVICE_VERSION` | `local-SNAPSHOT` | Service version for contract registration |
