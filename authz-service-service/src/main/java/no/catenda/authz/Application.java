package no.catenda.authz;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class Application {

  /**
   * Instructions to run the application:
   * 1. Run 'docker compose up' in the main directory of this repository
   *    (this will start docker-compose with all dependencies)
   * 2. Run the application with the 'local' profile (this profile is activeated by default in application.yaml)
   */
  public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

}
