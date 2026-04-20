package no.catenda.authz.infrastructure.persistence;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import no.catenda.authz.domain.main.MainEntity;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * Parent configuration for all persistence-related setup.
 * Important sidenote: @Import applies @Configuration annotation on imported classes.
 */
@Configuration
@EnableJpaRepositories
@EntityScan(basePackageClasses = MainEntity.class)
@Import(
    AutoRotatingDataSourceConfig.class
)
@Slf4j
public class PersistenceConfig {

  @PostConstruct
  void postConstruct() {
    log.info("Spring-Config applied: {}", this);
  }
}
