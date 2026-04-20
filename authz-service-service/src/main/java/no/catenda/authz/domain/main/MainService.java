package no.catenda.authz.domain.main;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class MainService {
  final MainEntityRepository repository;
  final GreetingProvider greetingProvider;

  @Transactional
  public MainEntity findOrCreateIfNotExisting(String name){
    return repository.findByName(name)
        .orElseGet(() -> {
          String greeting = greetingProvider.getGreeting(name);
          return repository.save(
              MainEntity.createNew(name, greeting));
        });
  }
}