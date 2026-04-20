package no.catenda.authz.infrastructure.rest.greetingservice;

import no.catenda.authz.infrastructure.rest.RestApiIntegrationConfigProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Parent configuration for integration with greeting-service.
 * Registers all beans required for this layer without package-scanning.
 */
@Configuration
@EnableConfigurationProperties
@EnableFeignClients(clients = GreetingServiceFeignClient.class)
@ConditionalOnExpression("${infrastructure.rest.greeting-service.enabled}")
@Import(
    FeignAutoConfiguration.class
)
public class GreetingServiceClientConfig {

  @Bean
  @ConfigurationProperties(prefix = "infrastructure.rest.greeting-service")
  RestApiIntegrationConfigProperties greetingServiceApiConfig(){
    return new RestApiIntegrationConfigProperties();
  }

  @Bean
  GreetingServiceClient greetingServiceClient(GreetingServiceFeignClient feignClient) {
    return new GreetingServiceClient(feignClient);
  }
}
