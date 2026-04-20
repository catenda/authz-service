package no.catenda.authz.domain.main;

import static no.catenda.authz.domain.main.MainEntityTestFactory.createNewMainEntity;
import static no.catenda.authz.testutils.RandomTestUtil.randomAlphanumericString;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MainServiceTest {

  @Mock
  MainEntityRepository repository;
  @Mock
  GreetingProvider greetingProvider;
  @InjectMocks
  MainService service;

  @Test
  void findOrCreateIfNotExisting__should_throwException__if_repositoryThrowsException() {
    // given
    var name = randomAlphanumericString();
    //and
    var exception = new RuntimeException("test-exception-4324");
    when(repository.findByName(name))
        .thenThrow(exception);

    // when/then
    assertThatThrownBy(() -> service.findOrCreateIfNotExisting(name))
        .isSameAs(exception);
  }

  @Test
  void findOrCreateIfNotExisting__should_returnAlreadyExistingEntity__if_repositoryReturnsEntity() {
    // given
    var name = randomAlphanumericString();
    //and
    var alreadyExisting = createNewMainEntity();
    when(repository.findByName(name))
        .thenReturn(Optional.of(alreadyExisting));

    // when/then
    assertThat(service.findOrCreateIfNotExisting(name))
        .isSameAs(alreadyExisting);
  }

  @Test
  void findOrCreateIfNotExisting__should_throwException__if_repositoryDoesntReturnEntity_andGreetingProviderThrowsException() {
    // given
    var name = randomAlphanumericString();
    //and
    when(repository.findByName(name))
        .thenReturn(Optional.empty());
    //and
    var exception = new RuntimeException("test-exception-23423");
    when(greetingProvider.getGreeting(name))
        .thenThrow(exception);

    // when/then
    assertThatThrownBy(() -> service.findOrCreateIfNotExisting(name))
        .isSameAs(exception);
  }

  @Test
  void findOrCreateIfNotExisting__should_returnNewEntity__if_repositoryDoesntReturnEntity_andGreetingProviderReturnsData() {
    // given
    var name = randomAlphanumericString();
    //and
    when(repository.findByName(name))
        .thenReturn(Optional.empty());
    //and
    var greeting = randomAlphanumericString();
    when(greetingProvider.getGreeting(name))
        .thenReturn(greeting);
    //and - trick to return same object that is passed in, but with id set (to simulate repository behavior of setting id on persisted entities)
    when(repository.save(any(MainEntity.class)))
        .thenAnswer(invocation -> {((MainEntity)invocation.getArgument(0)).setId(UUID.randomUUID()); return (MainEntity)invocation.getArgument(0);});

    // when/then
    assertThat(service.findOrCreateIfNotExisting(name))
        .satisfies(created -> {
          assertThat(created.getId()).isNotNull();
          assertThat(created)
              .extracting(MainEntity::getName, MainEntity::getGreeting)
              .containsExactly(name, greeting);
        });
  }
}