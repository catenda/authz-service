package no.catenda.authz.infrastructure.persistence.repository;

import static no.catenda.authz.SharedContainers.POSTGRES;

import no.catenda.authz.infrastructure.persistence.PersistenceConfig;
import org.junit.jupiter.api.Tag;
import org.springframework.boot.data.jpa.test.autoconfigure.AutoConfigureDataJpa;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

/**
 * Parent class for all integration tests related to persistence layer.
 * Starts all expected database infrastructure and application context SLICE related to it.
 * Thanks to reusing it, there will be no context refresh/reload between the tests, which makes them faster to execute.
 */
@AutoConfigureDataJpa
//apply all persistence-related configuration
@Import(PersistenceConfig.class)
//no web enviroment required for persistence
//at least one classe needs to be provided to disable default search for @SpringBootApplication and avoid starting whole application context
@SpringBootTest(webEnvironment = WebEnvironment.NONE, classes = {
    MainEntityRepositorySpringData.class
})
@ActiveProfiles("integration-infra-persistence")
@Tag("integration-infra-persistence")
public class IntegrationTestPersistenceTestParent {

  @Autowired
  protected MainEntityRepositorySpringData mainEntityRepositorySpringData;

  //run containers before whole context starts
  static {
    POSTGRES.start();
  }

  @DynamicPropertySource
  static void startPostgresAndSetConfigPropertyToRandomizedMappedPort(DynamicPropertyRegistry r) {
    r.add("integration_test.postgres.randomized_port", () -> POSTGRES.getMappedPort(5432));
  }
}