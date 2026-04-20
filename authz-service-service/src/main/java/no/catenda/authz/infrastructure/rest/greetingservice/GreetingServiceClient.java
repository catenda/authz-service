package no.catenda.authz.infrastructure.rest.greetingservice;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import no.catenda.authz.domain.main.GreetingProvider;

/**
 * Adapter (from hexagonal architecture) that delivers implementation for domain-expectations
 * defined in {@link GreetingProvider}. Hides the details of how the domain expectations are
 * fulfilled, and delivers a clean API for the domain layer to use.
 */
@RequiredArgsConstructor
@Slf4j
class GreetingServiceClient implements GreetingProvider {

  private final GreetingServiceFeignClient feignClient;

  @Override
  public String getGreeting(String name) {
    return feignClient.getGreeting(name).getGreeting();
  }
}
