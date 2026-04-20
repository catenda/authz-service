package no.catenda.authz.contract.consumer;

import no.catenda.authz.contract.JudgeDClient;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

/**
 * Parent class for consumer contract tests.
 * Provides shared configuration and utilities for publishing expectations to the Judge-d server.
 *
 * <p>Consumer tests are lightweight — no Spring context, no database, no WireMock.
 *
 * <p>To run: {@code mvn test -Dtest.contract.enabled=true}
 */

@Tag("contract")
class ConsumerContractTestParent {

  protected static final String SERVICE_NAME = "authz-service-service";

  protected JudgeDClient judgeDClient() {
    return new JudgeDClient(resolveJudgeDBaseUrl());
  }

  protected String resolveJugetDServiceVersion() {
    return System.getProperty("judge-d.service-version",
        System.getenv().getOrDefault("JUDGE_D_SERVICE_VERSION", "local-SNAPSHOT"));
  }

  protected String extractProviderName(String pactFileName) {
    // pact-gen generates files named: {consumer}-{provider}.json
    var withoutExtension = pactFileName.replace(".json", "");
    var prefix = SERVICE_NAME + "-";
    return withoutExtension.startsWith(prefix)
        ? withoutExtension.substring(prefix.length())
        : withoutExtension;
  }

  private String resolveJudgeDBaseUrl() {
    var url = System.getProperty("judge-d.base-url", System.getenv("JUDGE_D_BASE_URL"));
    if (url == null || url.isBlank()) {
      throw new IllegalStateException(
          "You have to provide system property 'judge-d.base-url' or environment variable 'JUDGE_D_BASE_URL' with a valid URL to Judge-D API");
    }
    return url;
  }
}
