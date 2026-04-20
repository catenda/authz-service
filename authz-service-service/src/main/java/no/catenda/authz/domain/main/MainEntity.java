package no.catenda.authz.domain.main;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "main_entities")
public class MainEntity {

  @Id
  private UUID id;

  private String name;

  private String greeting;

  static MainEntity createNew(String name, String greeting) {
    return new MainEntity()
        .setId(UUID.randomUUID())
        .setName(name)
        .setGreeting(greeting);
  }
}