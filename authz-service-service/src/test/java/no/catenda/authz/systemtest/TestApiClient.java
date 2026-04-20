package no.catenda.authz.systemtest;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.http.Header;
import io.restassured.response.Response;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import no.catenda.authz.domain.main.MainEntity;
import no.catenda.authz.interfaces.rest.main.MainResource;
import no.catenda.authz.interfaces.rest.main.MainResponseDto;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

/**
 * Family of test API clients that can be used in system/e2e tests to interact with the service under test.
 */
@RequiredArgsConstructor
public abstract class TestApiClient {

  final ObjectMapper objectMapper;
  final Function<String, String> validJwtTokenProvider;

  public void assertStatusOk(Response apiResponse) {
    assertThat(apiResponse.getStatusCode())
        .withFailMessage(
            "Expected HttpStatus.OK (200), but was: %s".formatted(apiResponse.getStatusCode()))
        .isEqualTo(HttpStatus.OK.value());
  }

  public void assertStatusBadRequest(Response apiResponse) {
    assertThat(apiResponse.getStatusCode())
        .withFailMessage("Expected HttpStatus.BAD_REQUEST (400), but was: %s".formatted(
            apiResponse.getStatusCode()))
        .isEqualTo(HttpStatus.BAD_REQUEST.value());
  }

  /**
   * Helper to invoke API exposed by MainResource.
   * Hides complexity of HTTP interactions from system tests that should focus on business flows.
   */
  public static class MainResourceCli extends TestApiClient {

    public MainResourceCli(ObjectMapper objectMapper, Function<String, String> validJwtTokenProvider) {
      super(objectMapper, validJwtTokenProvider);
    }

    @SneakyThrows
    public Response sendHttpRequestGetMain(String name) {
      return RestAssured.given()
          .header(
              new Header(HttpHeaders.AUTHORIZATION, "Bearer " + validJwtTokenProvider.apply(name)))
          .get(MainResource.PATH_GET_MAIN_ENTITY);
    }

    @SneakyThrows
    public void assertApiResponseMainEntityNew(Response apiResponse, String expectedName, String expectedGreetingPattern) {
      var responseBody = deserializeApiResponse(apiResponse);
      //assert - not null
      assertThat(responseBody.getUuid())
          .isNotNull();
      //assert - equals
      assertThat(responseBody)
          .extracting(MainResponseDto::getName)
          .isEqualTo(expectedName);
      //and - pattern based validation
      assertThat(responseBody.getGreeting())
          .containsPattern(expectedGreetingPattern);

    }

    @SneakyThrows
    public void assertApiResponseMainEntityAlreadyExisting(Response apiResponse, MainEntity alreadyExisting) {
      var responseBody = deserializeApiResponse(apiResponse);
      //assert
      assertThat(responseBody.getUuid())
          .isNotNull();
      //and
      assertThat(responseBody)
          .extracting(MainResponseDto::getName, MainResponseDto::getGreeting)
          .containsExactly(alreadyExisting.getName(), alreadyExisting.getGreeting());
    }

    @SneakyThrows
    public MainResponseDto deserializeApiResponse(Response apiResponse) {
      return objectMapper.readValue(apiResponse.getBody().print(),
          new TypeReference<MainResponseDto>() {
          });
    }
  }
}