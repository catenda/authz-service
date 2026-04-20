package no.catenda.authz.domain.main;

import static java.util.UUID.randomUUID;
import static no.catenda.authz.testutils.RandomTestUtil.randomAlphanumericString;

import java.util.UUID;
import lombok.experimental.UtilityClass;

@UtilityClass
public class MainEntityTestFactory {

  public static MainEntity createNewMainEntity() {
    return new MainEntity()
        .setId(randomUUID())
        .setName(randomAlphanumericString())
        .setGreeting(randomAlphanumericString());
  }

  public static MainEntity createNewMainEntity(String name) {
    return new MainEntity()
        .setId(randomUUID())
        .setName(name)
        .setGreeting(randomAlphanumericString());
  }

  public static MainEntity createNewMainEntity(String name, String greeting) {
    return new MainEntity()
        .setId(randomUUID())
        .setName(name)
        .setGreeting(greeting);
  }

  public static MainEntity createNewMainEntity(String uuid, String name, String greeting) {
    return new MainEntity()
        .setId(UUID.fromString(uuid))
        .setName(name)
        .setGreeting(greeting);
  }
}