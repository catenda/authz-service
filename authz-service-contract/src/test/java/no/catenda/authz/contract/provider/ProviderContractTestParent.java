package no.catenda.authz.contract.provider;

import static no.catenda.authz.SharedContainers.POSTGRES;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import no.catenda.authz.Application;
import org.junit.jupiter.api.AfterAll;
import no.catenda.authz.testutils.SecurityUtils;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Parent class for provider contract tests.
 * Starts the full application context with all required infrastructure (PostgreSQL, WireMock)
 * so that the OpenAPI specification can be extracted from the running service and published to Judge-d.
 *
 * <p>To run: {@code mvn test -Dtest.contract.enabled=true}
 */

@Tag("contract")
@SpringBootTest(classes = {Application.class}, webEnvironment = RANDOM_PORT)
@ActiveProfiles(profiles = {"system"})
@TestPropertySource(properties = {
    "infrastructure.rest.greeting-service.base-url=http://localhost:" + ProviderContractTestParent.WIREMOCK_PORT
})
class ProviderContractTestParent {
  static final int WIREMOCK_PORT = 8056;

  private static WireMockServer wireMockServer;

  @LocalServerPort
  int port;

  // Same keys as in the started Spring Security context (application-system.yml)
  protected SecurityUtils securityUtils = new SecurityUtils(
      "/keys/local-public.pem",
      "/keys/local-private.pem"
  );

  //run containers before whole context starts
  static {
    POSTGRES.start();
  }

  @DynamicPropertySource
  static void startPostgresAndSetConfigPropertyToRandomizedMappedPort(DynamicPropertyRegistry r) {
    r.add("system_test.postgres.randomized_port", () -> POSTGRES.getMappedPort(5432));
  }

  @BeforeAll
  static void startWireMock() {
    wireMockServer = new WireMockServer(WireMockConfiguration.options().port(WIREMOCK_PORT));
    wireMockServer.start();
  }

  @AfterAll
  static void stopWireMock() {
    wireMockServer.stop();
  }

  @BeforeEach
  void resetWireMock() {
    wireMockServer.resetAll();
  }

  protected static WireMockServer wireMock() {
    return wireMockServer;
  }

  protected String fetchOpenApiSpec() {
    return WebClient.builder()
        .baseUrl("http://localhost:" + port)
        .build()
        .get()
        .uri("/v3/api-docs")
        .header("Authorization", "Bearer " + securityUtils.createValidJWT())
        .retrieve()
        .bodyToMono(String.class)
        .block();
  }

  protected String resolveJudgeDBaseUrl() {
    var url = System.getProperty("judge-d.base-url", System.getenv("JUDGE_D_BASE_URL"));
    if (url == null || url.isBlank()) {
      throw new IllegalStateException(
          "You have to provide system property 'judge-d.base-url' or environment variable 'JUDGE_D_BASE_URL' with a valid URL to Judge-D API");
    }
    return url;
  }

  protected String resolveServiceVersion() {
    return System.getProperty("judge-d.service-version",
        System.getenv().getOrDefault("JUDGE_D_SERVICE_VERSION", "local-SNAPSHOT"));
  }
}
