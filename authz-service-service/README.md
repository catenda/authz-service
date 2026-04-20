# authz-service Service

Service implementation for authz-service domain.

## Local Execution

<b>Perquisites</b>
1. Remember to run all maven terminal commands run from `authz-service-service` module or from the parent module with `-pl authz-service-service` option.
2. Set proper Spring-Profile (ex. `local`) as default configuration expects some environment-based placeholders to be set.
3. Make sure that expected infrastructure (ex. database) is available. Use `docker compose up` from parent-folder to start it locally.

<b>Execution</b>
* Using Maven: `mvn spring-boot:run -Dspring-boot.run.profiles=local`
* IntelliJ IDEA
  * Already available run configuration `Application - profile: local`
  * Manually: Run -> Edit Configurations -> Spring Boot -> Active profiles -> local
* Using Docker: see below

## Build and execute docker-image locally

### Build Docker Image

Crete JAR artifact and build docker image with tag `authz-service:0.0.1-SNAPSHOT` and `authz-service:latest`:

```aiignore
mvn clean -DskipTests package 
docker build --tag authz-service:0.0.1-SNAPSHOT .
docker tag authz-service:0.0.1-SNAPSHOT authz-service:latest
```

Same single line:
```aiignore
mvn clean -DskipTests package && docker build --tag authz-service:0.0.1-SNAPSHOT . && docker tag authz-service:0.0.1-SNAPSHOT authz-service:latest
```

### Execute Docker Image

Run service docker image attaching it to docker-compose created network:

```aiignore
docker run --network authz-service-service_default -e CLOUD_ENVIRONMENT=local -e JVM_OPTS=" -Dspring.profiles.active=docker" authz-service
```

Sidenotes:
- Above commend assumes that infrastructure is started using `docker compose up` from `authz-service-service` module.
  It creates internal network `authz-service-service_default` which name has to be provided directly trough --network parameter.
  If infrastructure is started differently, make sure to adjust network name or use `--network=host` if applicable.

## Tests

Test do include include 5 types:
- implemented in the service module
    - *Unit* - functional unit/class level, use in-memory mocks
    - *Integration* - for exposed interfaces and infrastructure components that do invoke communication protocols against external dependencies (ex. database, message broker).
      They should provide a test container configuration to be executed locally and in CI pipelines.
      For interfaces (ex. exposed REST API), domain should be mocked to focus on tested API, not business logic.
    - *System* (/Functional) - black box tests that should not mock anything locally.
      All external infrastructure should be started by testcontainers.
      Test implementation should focus on business flows invoked from the outside (ex. REST API) and not on technical details (ex. database queries), as those should be covered by integration tests.
- implemented in [Contract module](../authz-service-contract/README.md)
    - *Contract* - verify API compatibility between services using [Judge-d](https://github.com/HLTech/judge-d).
      Provider tests extract the OpenAPI spec and publish it as capabilities. Consumer tests publish expectations (Pact JSON) towards external APIs.
      Judge-d validates compatibility server-side. Disabled by default — require `-Dtest.contract.enabled=true`.
- implemented in [E2E module](../authz-service-e2e/README.md)
    - *E2E* - black box tests expected to run against external environment (ex. staging).
      They should also focus on core business flows (as system tests) but due to environment setup complexity (ex. database content) they should cover smaller scope.

### Execution

* Unit + Integration + System: `mvn test`
* Contract: `mvn test -pl authz-service-contract -Dtest.contract.enabled=true`

Pick specific test type:
* Integration-Persistence: `mvn test -Dgroups="integration-persistence"`
* System: `mvn test -Dgroups="system"`

### Code Coverage (JaCoCo)

This project uses [JaCoCo](https://www.jacoco.org/) to measure test code coverage.

#### Thresholds

Running `./mvnw verify` locally enforces minimum coverage:
- **Line coverage**: 80%
- **Branch coverage**: 50%

If coverage drops below these thresholds, the build will fail. In CI, coverage reports are generated per test type (unit, integration, system) and uploaded as artifacts for visibility, but thresholds are not enforced (since each job runs only a subset of tests).

#### Viewing the report locally

```bash
./mvnw verify -pl authz-service-service
open authz-service-service/target/site/jacoco/index.html
```

#### Exclusions

The following are excluded from coverage measurement:
- Lombok-generated code (via `@Generated` annotation, configured in `lombok.config`)
- Spring Boot application main class (`*Application`)
- Configuration classes (`*Config`, `*Configuration`, `*Properties`)
- DTOs and request/response objects (`interfaces/rest/**/dto/**`)

#### CI artifacts

Each test job uploads a JaCoCo report as a build artifact (`jacoco-report-*`), downloadable from the GitHub Actions run summary.

## Infrastructure

- [How to create a new RDS database (Staging & Production)](../docs/rds-database-setup.md)

### Kubernetes deployment

The service is deployed to EKS using [Kustomize](https://kustomize.io/) with environment-specific overlays:

```
authz-service-service/src/main/kubernetes/kustomize/
├── base/                    # Shared resources (Deployment, Service, ConfigMap, ServiceAccount, SecretProviderClass)
└── overlays/
    ├── staging/             # Staging-specific config and patches
    └── prod/                # Production-specific config and patches
```

Key infrastructure components:
- **AWS Secrets Manager** — database credentials are mounted via the [Secrets Store CSI Driver](https://secrets-store-csi-driver.sigs.k8s.io/) (`SecretProviderClass` in `db-secret.yaml`)
- **IAM Roles for Service Accounts (IRSA)** — the `ServiceAccount` is annotated with an IAM role ARN for AWS API access (`serviceaccount.yaml`)
- **RDS database name** — resolved at deploy time from the service name (hyphens and underscores stripped), injected into `config-envs.properties` via the Deploy workflow
