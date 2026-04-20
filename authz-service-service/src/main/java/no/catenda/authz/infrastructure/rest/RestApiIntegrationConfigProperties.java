package no.catenda.authz.infrastructure.rest;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

/**
 * Universal configuration properties for REST API integrations.
 * This class can be extended by specific integration configuration classes to include common properties such as base URL, timeout settings, etc.
 */
@Data
@Slf4j
public class RestApiIntegrationConfigProperties {
  private String baseUrl;

  @PostConstruct
  void postConstruct() {
    log.info("Spring-Config-Properties registered: {}", this);
  }
}
