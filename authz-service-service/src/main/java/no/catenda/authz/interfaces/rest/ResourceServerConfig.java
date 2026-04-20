package no.catenda.authz.interfaces.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import no.catenda.authz.utils.DefaultObjectMapperFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Slf4j
@Configuration
//apply component-scan on the content of this package to make sure that all REST controllers / exception handlers etc are registered.
//this is important for test-slicing approach used in integration tests for web layer
@ComponentScan
@Import(ResourceExceptionHandler.class)
public class ResourceServerConfig {

  @Bean
  public SecurityFilterChain configure(HttpSecurity http) throws Exception {
    return http
        .authorizeHttpRequests(authz -> authz
            .requestMatchers("/v3/api-docs/**").permitAll()
            .requestMatchers("/swagger-ui/**").permitAll()
            .requestMatchers("/swagger-ui.html").permitAll()
            .requestMatchers("/actuator/**").permitAll()
            .anyRequest().authenticated()
        )
        .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()))
        .build();
  }

  /**
   * Registers a custom ObjectMapper as the default for all REST controllers.
   */
  @Bean
  ObjectMapper objectMapper() {
    return DefaultObjectMapperFactory.create();
  }
}