package no.catenda.authz.systemtest;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathMatching;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.http.MimeType;
import lombok.RequiredArgsConstructor;
import no.catenda.authz.domain.main.GreetingProvider;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;

/**
 * Family of utility tools for mocking external HTTP APIs.
 * Use specific subclass for specific external API, e.g. {@link GreetingService}.
 */
@RequiredArgsConstructor
public abstract class ExternalApiMock {
  protected final WireMockServer server;

  /**
   * Utility tool for mocking external HTTP API for 'GreetingService'.
   * Allows to have business-based system-tests, not burden with technical details of HTTP interactions.
   * Expects {@link WireMockServer} to be already running to configure its behaviour.
   * Relates to implementations of {@link GreetingProvider}
   *
   */
  public static class GreetingService extends ExternalApiMock {

    public GreetingService(WireMockServer server) {
      super(server);
    }

    public void mockApiResponseGetGreetingWithOk(String greetingResponse) {
      server.givenThat(get(urlPathEqualTo("/greeting/"))
          .willReturn(aResponse()
              .withStatus(HttpStatus.OK.value())
              .withHeader(HttpHeaders.CONTENT_TYPE, MimeType.JSON.toString())
              .withBody("{\"greeting\": \"%s\"}".formatted(greetingResponse))
          ));
    }

    public void verifyNoInteractions() {
      server.verify(0, getRequestedFor(urlPathMatching("/greeting.*")));
    }
  }
}
