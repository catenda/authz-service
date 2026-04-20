package no.catenda.authz.e2e;

import java.util.Optional;
import java.util.function.Function;
import lombok.Getter;
import lombok.Value;
import no.catenda.authz.testutils.SecurityUtils;

public class E2EProperties {

  @Getter
  final static EnvironmentProps envProps = initializeProperties();

  /**
   * Initialize properties from predefined environment configurations (e.g., local, etc.) or list of system properties if no predefined environment is specified.
   */
  private static EnvironmentProps initializeProperties(){
    return Optional.ofNullable(System.getProperty("test.e2e.environment"))
        .map(envName -> switch (envName) {
          case "local" -> new EnvironmentProps(
              "http://localhost:8080",
              "jdbc:postgresql://localhost:5433/authz-service?user=authz-service&password=authz-service",
              name -> new SecurityUtils(
                  "/keys/local-public.pem",
                  "/keys/local-private.pem"
              ).createValidJWT(name)
          );
          default -> throw new IllegalArgumentException("Invalid environment name provided: %s".formatted(envName));
        })
        .orElseGet(EnvironmentProps::createFromSystemProperties);
  }

  /**
   * Environment properties required for executing e2e tests.
   * Can be initialized from system properties or via predefined environment configurations (e.g., local, etc.).
   */
  @Value
  public static class EnvironmentProps {

    String baseApiUrl;
    String databaseUrl;
    Function<String, String> jwtProvider;

    EnvironmentProps(
        String baseApiUrl,
        String databaseUrl,
        Function<String, String> jwtProvider) {
      this.baseApiUrl = baseApiUrl;
      this.databaseUrl = databaseUrl;
      this.jwtProvider = jwtProvider;

      assert baseApiUrl != null && !baseApiUrl.isBlank() : "Base API URL must be provided";
      assert databaseUrl != null && !databaseUrl.isBlank() : "Database URL must be provided";
      assert jwtProvider != null : "JWT provider must be provided";
    }

    static EnvironmentProps createFromSystemProperties() {
      return new EnvironmentProps(
          Optional.ofNullable(System.getProperty("test.e2e.baseApiUrl"))
              .orElseThrow(() -> new IllegalArgumentException(
                  "Base API URL must be provided, please provide it via system property 'test.e2e.baseApiUrl'")),
          Optional.ofNullable(System.getProperty("test.e2e.databaseUrl"))
              .orElseThrow(() -> new IllegalArgumentException(
                  "Database URL must be provided, please provide it via system property 'test.e2e.databaseUrl'")),
          Optional.ofNullable(System.getProperty("test.e2e.jwt"))
              .map(token -> (Function<String, String>) (name) -> token)
              .orElseThrow(() -> new IllegalArgumentException(
                  "JWT must be provided, please provide it via system property 'test.e2e.jwt'"))
      );
    }
  }
}