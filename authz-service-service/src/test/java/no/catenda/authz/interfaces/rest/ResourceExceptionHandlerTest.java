package no.catenda.authz.interfaces.rest;

import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ResourceExceptionHandlerTest extends ResourceIntegrationTestParent{

  @Test
  @SneakyThrows
  void handleRuntimeException() {
    //expect
    mockMvc.perform(get("/throwException/RuntimeException")
            .header("Authorization", "Bearer " + securityUtils.createValidJWT()))
        .andExpect(status().is5xxServerError())
        .andExpect(header().string(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
        .andExpect(jsonPath("$.details").value("An unexpected error occurred: test-exception-RuntimeException"));
  }

  @Test
  @SneakyThrows
  void handleIllegalStateException() {
    //expect
    mockMvc.perform(get("/throwException/IllegalStateException")
            .header("Authorization", "Bearer " + securityUtils.createValidJWT()))
        .andExpect(status().is5xxServerError())
        .andExpect(header().string(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
        .andExpect(jsonPath("$.details").value("An unexpected error occurred: test-exception-IllegalStateException"));
  }

  @Test
  @SneakyThrows
  void handleIllegalArgumentException() {
    //expect
    mockMvc.perform(get("/throwException/IllegalArgumentException")
            .header("Authorization", "Bearer " + securityUtils.createValidJWT()))
        .andExpect(status().isBadRequest())
        .andExpect(header().string(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE))
        .andExpect(jsonPath("$.details").value("An unexpected error occurred: test-exception-IllegalArgumentException"));
  }

  /**
   * Tool for throwing exceptions from a controller to test the ResourceExceptionHandler.
   */
  @RestController
  static class ControllerExceptionThrowingResource {
    @GetMapping("/throwException/RuntimeException")
    void throwRuntimeException() {
      throw new RuntimeException("test-exception-RuntimeException");
    }

    @GetMapping("/throwException/IllegalArgumentException")
    void throwIllegalArgumentException() {
      throw new IllegalArgumentException("test-exception-IllegalArgumentException");
    }

    @GetMapping("/throwException/IllegalStateException")
    void throwIllegalStateException() {
      throw new IllegalStateException("test-exception-IllegalStateException");
    }
  }
}