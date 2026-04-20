package no.catenda.authz.contract;

import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * HTTP client for communicating with Judge-d server.
 * Provides methods to publish service capabilities (OpenAPI spec) and expectations (Pact JSON),
 * and to validate contract compatibility against an environment.
 *
 * @see <a href="https://github.com/HLTech/judge-d">Judge-d</a>
 */
public class JudgeDClient {

  private final WebClient webClient;

  public JudgeDClient(String baseUrl) {
    this.webClient = WebClient.builder()
        .baseUrl(baseUrl)
        .build();
  }

  /**
   * Publishes provider capabilities (OpenAPI/Swagger spec) to Judge-d.
   *
   * @param serviceName service name as registered in Judge-d
   * @param version     service version
   * @param openApiJson OpenAPI specification JSON string
   */
  public void publishCapabilities(String serviceName, String version, String openApiJson) {
    var body = Map.of(
        "capabilities", Map.of(
            "rest", Map.of(
                "value", openApiJson,
                "mimeType", "application/json"
            )
        ),
        "expectations", Map.of()
    );

    webClient.post()
        .uri("/contracts/services/{serviceName}/versions/{version}", serviceName, version)
        .header("Content-Type", "application/json")
        .body(Mono.just(body), Map.class)
        .retrieve()
        .toBodilessEntity()
        .block();
  }

  /**
   * Publishes consumer expectations (Pact JSON) to Judge-d.
   *
   * @param serviceName  consumer service name
   * @param version      consumer service version
   * @param providerName provider service name that the consumer depends on
   * @param pactJson     Pact JSON string describing expected interactions
   */
  public void publishExpectations(String serviceName, String version, String providerName, String pactJson) {
    var body = Map.of(
        "capabilities", Map.of(),
        "expectations", Map.of(
            providerName, Map.of(
                "rest", Map.of(
                    "value", pactJson,
                    "mimeType", "application/json"
                )
            )
        )
    );

    webClient.post()
        .uri("/contracts/services/{serviceName}/versions/{version}", serviceName, version)
        .header("Content-Type", "application/json")
        .body(Mono.just(body), Map.class)
        .retrieve()
        .toBodilessEntity()
        .block();
  }

  /**
   * Validates contract compatibility for a service version against a given environment.
   *
   * @param serviceName service name
   * @param version     service version
   * @param environment target environment name
   * @return validation report as JSON string
   */
  public String validateCompatibility(String serviceName, String version, String environment) {
    return webClient.get()
        .uri(uriBuilder -> uriBuilder
            .path("/environment-compatibility-report/{serviceName}:{version}")
            .queryParam("environment", environment)
            .build(serviceName, version))
        .retrieve()
        .bodyToMono(String.class)
        .block();
  }
}
