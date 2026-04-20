package no.catenda.authz.infrastructure.rest.greetingservice;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static no.catenda.authz.infrastructure.rest.greetingservice.GreetingServiceFeignClient.URL_PATH_GREETING;
import static no.catenda.authz.testutils.RandomTestUtil.randomAlphanumericString;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.tomakehurst.wiremock.http.MimeType;
import no.catenda.authz.infrastructure.rest.IntegrationTestInfraRestTestParent;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;


class GreetingServiceClientIntegrationTest extends IntegrationTestInfraRestTestParent {

  @Test
  void getGreeting__shouldThrowException__whenExternalApiReturns400() {
    //given
    var name = randomAlphanumericString();
    //and
    externalApiMock.givenThat(get(urlPathEqualTo(URL_PATH_GREETING))
            .withQueryParam("name", equalTo(name))
        .willReturn(aResponse()
            .withStatus(HttpStatus.BAD_REQUEST.value())
                .withHeader(HttpHeaders.CONTENT_TYPE, MimeType.JSON.toString())
                .withBody("{\"error\": \"Bad request test example\"}")));

    //expect
    assertThatThrownBy(() -> greetingServiceCli.getGreeting(name))
        .isInstanceOf(FeignException.BadRequest.class);
  }

  @Test
  void getGreeting__shouldReturnNull__whenExternalApiReturns200_withEmptyJSON() {
    //given
    var name = randomAlphanumericString();
    //and
    externalApiMock.givenThat(get(urlPathEqualTo(URL_PATH_GREETING))
        .withQueryParam("name", equalTo(name))
        .willReturn(aResponse()
            .withStatus(HttpStatus.OK.value())
            .withHeader(HttpHeaders.CONTENT_TYPE, MimeType.JSON.toString())
            .withBody("{}")
        ));

    //expect
    assertThat(greetingServiceCli.getGreeting(name))
        .isNull();
  }

  @Test
  void getGreeting__shouldReturnGreeting__whenExternalApiReturns200_withValidJSON() {
    //given
    var name = randomAlphanumericString();
    //and
    externalApiMock.givenThat(get(urlPathEqualTo(URL_PATH_GREETING))
        .withQueryParam("name", equalTo(name))
        .willReturn(aResponse()
            .withStatus(HttpStatus.OK.value())
            .withHeader(HttpHeaders.CONTENT_TYPE, MimeType.JSON.toString())
            .withBody("{\"greeting\": \"Hello %s\"}".formatted(name))
        ));

    //expect
    assertThat(greetingServiceCli.getGreeting(name))
        .isEqualTo("Hello %s".formatted(name));
  }
}
