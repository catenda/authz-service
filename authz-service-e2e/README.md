# authz-service E2E Tests

End-to-end tests for authz-service domain.

## Local Execution

<b>Perquisites</b>
1. Remember to run all maven terminal commands run from `authz-service-e2e` module or from the parent module with `-pl authz-service-e2e` option.
2. For tests to run multiple environment properties need to be set.
   You can use pre-defined environment (ex. local) trough VM option: §`-Dtest.e2e.environment=local`
   Other way is to provide all of the required variables listed in file: `E2EProperties.java`
3. Make sure that expected service and its infrastructure (ex. database) are available.
4. <b>E2E tests are disabled by default</b> due to requirement for already running service.
   To enable them you need to set `-Dtest.e2e.enabled=true` VM option.

In short always add (and change `local` to other env):
`-Dtest.e2e.enabled=true -Dtest.e2e.environment=local`

<b>Execution</b>
* IntelliJ IDEA
    * Already available run configuration `E2E tests - local`
* Maven - TODO/IN_PROGRESS