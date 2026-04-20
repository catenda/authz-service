package no.catenda.authz.contract.provider;

import static org.assertj.core.api.Assertions.assertThat;

import no.catenda.authz.contract.JudgeDClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/**
 * Extracts the OpenAPI specification from the running application and publishes it
 * as provider capabilities to the Judge-d server.
 *
 * <p>The service name and version are resolved from system properties:
 * <ul>
 *   <li>{@code judge-d.base-url} — Judge-d server URL (env: {@code JUDGE_D_BASE_URL})</li>
 *   <li>{@code judge-d.service-version} — service version (env: {@code JUDGE_D_SERVICE_VERSION})</li>
 * </ul>
 */
// important - disabled by default 'mvn test' invocations, enable with: -Dtest.contract.enabled=true
@EnabledIfSystemProperty(named = "test.contract.enabled", matches = "true")
class PublishProviderCapabilitiesTest extends ProviderContractTestParent {

  private static final String SERVICE_NAME = "authz-service-service";

  @Test
  void should_publish_openapi_spec_as_capabilities_to_judge_d() {
    // given
    var openApiSpec = fetchOpenApiSpec();
    assertThat(openApiSpec).isNotBlank();

    var judgeDClient = new JudgeDClient(resolveJudgeDBaseUrl());
    var version = resolveServiceVersion();

    // when & then — publishes capabilities; will throw on non-2xx response
    judgeDClient.publishCapabilities(SERVICE_NAME, version, openApiSpec);
  }
}
