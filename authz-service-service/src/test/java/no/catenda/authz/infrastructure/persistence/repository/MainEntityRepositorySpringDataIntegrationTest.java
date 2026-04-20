package no.catenda.authz.infrastructure.persistence.repository;

import static no.catenda.authz.domain.main.MainEntityTestFactory.createNewMainEntity;
import static org.assertj.core.api.Assertions.assertThat;

import no.catenda.authz.domain.main.MainEntity;
import no.catenda.authz.testutils.RandomTestUtil;
import org.junit.jupiter.api.Test;

class MainEntityRepositorySpringDataIntegrationTest extends IntegrationTestPersistenceTestParent {

  @Test
  void findById__should_return_object__that_was_persisted() {
    //given
    var name = RandomTestUtil.randomAlphanumericString();
    var saved = mainEntityRepositorySpringData.save(
        createNewMainEntity(name));

    //when
    var retrieved = mainEntityRepositorySpringData.findById(saved.getId());

    //then
    assertThat(retrieved)
        .isNotEmpty()
        .get()
        .extracting(MainEntity::getName)
        .isEqualTo(name);
  }
}