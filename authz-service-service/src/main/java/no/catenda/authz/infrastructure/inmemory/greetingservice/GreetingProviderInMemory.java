package no.catenda.authz.infrastructure.inmemory.greetingservice;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import no.catenda.authz.domain.main.GreetingProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Component;

/**
 * Fallback if REST integration isn't available. Allows service to work fine on STAGING and PROD
 * where no greeting-service-api is available.
 */
@ConditionalOnExpression("!${infrastructure.rest.greeting-service.enabled}")
@Component
@Slf4j
public class GreetingProviderInMemory implements GreetingProvider {

  @Override
  public String getGreeting(String name) {
    return "In-Memory-Greeting-Provider - howdy " + name + "!";
  }

  @PostConstruct
  void postConstruct(){
    log.warn("Registered {} - IN MEMORY {} implementation", this.getClass().getName(), GreetingProvider.class.getName());
  }
}
