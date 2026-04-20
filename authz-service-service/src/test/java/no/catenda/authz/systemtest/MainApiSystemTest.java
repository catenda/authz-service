package no.catenda.authz.systemtest;

import static no.catenda.authz.domain.main.MainEntityTestFactory.createNewMainEntity;
import static no.catenda.authz.testutils.RandomTestUtil.randomAlphanumericString;
import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;


class MainApiSystemTest extends SystemTestParent {

  @Test
  void api_main__should_create_main_entity_and_return_it__when_not_existing() {
    //given
    String preferredUsername = "test-system-0001-%s".formatted(randomAlphanumericString());
    //and
    String externalApiGreeting = "Howdy!";
    greetingServiceMock.mockApiResponseGetGreetingWithOk(externalApiGreeting);

    //expect
    assertThat(apiCliMain.sendHttpRequestGetMain(preferredUsername))
        .satisfies(resp -> {
          apiCliMain.assertStatusOk(resp);
          apiCliMain.assertApiResponseMainEntityNew(resp, preferredUsername, externalApiGreeting);
        });
    //and
    assertThat(mainEntityRepo.findByName(preferredUsername))
        .isNotEmpty();
  }

  @Test
  void api_main__should_return_main_entity__when_already_existing() {
    //given
    String preferredUsername = "test-system-0002-%s".formatted(randomAlphanumericString());
    //and
    var alreadyExisting = mainEntityRepo.save(
        createNewMainEntity(preferredUsername));

    //expect
    assertThat(apiCliMain.sendHttpRequestGetMain(preferredUsername))
        .satisfies(resp -> {
          apiCliMain.assertStatusOk(resp);
          apiCliMain.assertApiResponseMainEntityAlreadyExisting(resp, alreadyExisting);
        });
    //and
    greetingServiceMock.verifyNoInteractions();
  }
}