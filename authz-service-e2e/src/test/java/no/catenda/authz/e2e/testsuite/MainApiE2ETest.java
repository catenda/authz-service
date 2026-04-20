package no.catenda.authz.e2e.testsuite;

import static no.catenda.authz.testutils.RandomTestUtil.randomAlphanumericString;
import static org.assertj.core.api.Assertions.assertThat;

import no.catenda.authz.domain.main.MainEntityTestFactory;
import no.catenda.authz.e2e.persistence.MainEntityE2ERepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

//important - all test should be disabled by default 'mvn test' invocations.
@EnabledIfSystemProperty(named = "test.e2e.enabled", matches = "true")
class MainApiE2ETest extends E2ETestParent {

  @Test
  void api_main__should_create_main_entity_and_return_it__when_not_existing() {
    //given
    String preferredUsername = "test-e2e-0001-%s".formatted(randomAlphanumericString());

    //expect
    assertThat(apiCliMain.sendHttpRequestGetMain(preferredUsername))
        .satisfies(resp -> {
          apiCliMain.assertStatusOk(resp);
          apiCliMain.assertApiResponseMainEntityNew(resp, preferredUsername, "Hello.*This is WireMock!");
        });
    //and - entity is in database
    database().withExtension(MainEntityE2ERepository.class,
        repository -> {
          var mainEntityOpt = repository.findByName(preferredUsername);
          assertThat(mainEntityOpt)
              .withFailMessage("Expected to find MainEntity with name: %s in database, but it was not found".formatted(preferredUsername))
              .isNotEmpty();
          return null;
        });
  }

  @Test
  void api_main__should_return_main_entity__when_already_existing() {
    //given
    var alreadyExisting = MainEntityTestFactory.createNewMainEntity()
        .setName("test-e2e-0002-%s".formatted(randomAlphanumericString()))
        .setGreeting(null);
    //and
    database().withExtension(MainEntityE2ERepository.class,
        repository -> repository.insertMainEntity(alreadyExisting));

    //expect
    assertThat(apiCliMain.sendHttpRequestGetMain(alreadyExisting.getName()))
        .satisfies(resp -> {
          apiCliMain.assertStatusOk(resp);
          apiCliMain.assertApiResponseMainEntityAlreadyExisting(resp, alreadyExisting);
        });
  }
}