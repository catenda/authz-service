package no.catenda.authz.interfaces.rest.main;

import static no.catenda.authz.domain.main.MainEntityTestFactory.createNewMainEntity;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import lombok.SneakyThrows;
import no.catenda.authz.domain.main.MainEntity;
import no.catenda.authz.interfaces.rest.ResourceIntegrationTestParent;
import org.junit.jupiter.api.Test;

class MainResourceIntegrationTest extends ResourceIntegrationTestParent {

  @Test
  @SneakyThrows
  void httpGet_main__should_return_UNAUTHORIZED__when_no_JWT() {
    //expect
    mockMvc.perform(get("/main"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void httpGet_main__should_return_UNAUTHORIZED__when_JWT_is_invalid() throws Exception {
    //given
    String token = securityUtils.createInvalidJWT();

    //expect
    mockMvc.perform(get("/v")
            .header("Authorization", "Bearer " + token))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void httpGet_main__should_return_OK_and_body_with_string__when_JWT_is_valid_withSub()
      throws Exception {
    //given
    String subName = "sub-name";
    String token = securityUtils.createValidJWT(null, subName);
    //and
    MainEntity mainEntity = createNewMainEntity();
    when(mainServiceMock.findOrCreateIfNotExisting("sub-name"))
        .thenReturn(
            mainEntity);

    //expect
    mockMvc.perform(get("/main")
            .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.uuid").value(mainEntity.getId().toString()))
        .andExpect(jsonPath("$.name").value(mainEntity.getName()))
        .andExpect(jsonPath("$.greeting").value(mainEntity.getGreeting()));
  }

  @Test
  void httpGet_main__should_return_OK_and_body_with_string__when_JWT_is_valid_withPreferredUsername()
      throws Exception {
    //given
    String preferredUsername = "test-preffered-username";
    String token = securityUtils.createValidJWT(preferredUsername);
    //and
    var mainEntity = createNewMainEntity();
    when(mainServiceMock.findOrCreateIfNotExisting(preferredUsername))
        .thenReturn(mainEntity);

    //expect
    mockMvc.perform(get("/main")
            .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.uuid").value(mainEntity.getId().toString()))
        .andExpect(jsonPath("$.name").value(mainEntity.getName()))
        .andExpect(jsonPath("$.greeting").value(mainEntity.getGreeting()));
  }
}
