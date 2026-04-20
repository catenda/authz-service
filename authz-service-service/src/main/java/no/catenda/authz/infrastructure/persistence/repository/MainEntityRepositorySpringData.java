package no.catenda.authz.infrastructure.persistence.repository;

import java.util.Optional;
import java.util.UUID;
import no.catenda.authz.domain.main.MainEntity;
import no.catenda.authz.domain.main.MainEntityRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Adapter (from hexagonal architecture) that delivers implementation for domain-expectations
 * defined in {@link MainEntityRepository}. Hides the details of how the domain expectations are
 * fulfilled, and delivers a clean API for the domain layer to use.
 */
@Repository
public interface MainEntityRepositorySpringData extends MainEntityRepository, JpaRepository<MainEntity, UUID> {

  MainEntity save(MainEntity entity);

  Optional<MainEntity> findById(UUID id);

  Optional<MainEntity> findByName(String name);
}
