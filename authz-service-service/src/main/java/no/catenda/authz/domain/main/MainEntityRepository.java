package no.catenda.authz.domain.main;

import java.util.Optional;
import java.util.UUID;

/**
 * Port (from hexagonal architecture) that represent expectations of the domain layer.
 * Is expected to be implemented by infrastructure layer adapters.
 */
public interface MainEntityRepository {

  MainEntity save(MainEntity entity);

  Optional<MainEntity> findById(UUID id);

  Optional<MainEntity> findByName(String name);
}