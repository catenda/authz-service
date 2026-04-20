package no.catenda.authz.infrastructure.rest.greetingservice;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@NoArgsConstructor
@Accessors(chain = false)
public class GreetingResponseDTO {
  private String greeting;
}
