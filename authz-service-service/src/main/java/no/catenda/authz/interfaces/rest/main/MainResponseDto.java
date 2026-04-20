package no.catenda.authz.interfaces.rest.main;

import java.util.UUID;
import lombok.Builder;
import lombok.Value;
import no.catenda.authz.domain.main.MainEntity;

@Value
@Builder
public class MainResponseDto {
  UUID uuid;
  String name;
  String greeting;

  static MainResponseDto createFrom(MainEntity entity) {
    return MainResponseDto.builder()
        .uuid(entity.getId())
        .name(entity.getName())
        .greeting(entity.getGreeting())
        .build();
  }
}