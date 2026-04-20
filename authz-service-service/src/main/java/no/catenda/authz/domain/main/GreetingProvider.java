package no.catenda.authz.domain.main;

/**
 * Port (from hexagonal architecture) that represent expectations of the domain layer.
 * Is expected to be implemented by infrastructure layer adapters.
 */
public interface GreetingProvider {

  String getGreeting(String name);
}