package no.catenda.authz.infrastructure.rest;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import no.catenda.authz.domain.main.GreetingProvider;
import no.catenda.authz.testutils.WiremockExtensionAddConnectionCloseHeader;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.http.converter.autoconfigure.HttpMessageConvertersAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import no.catenda.authz.infrastructure.rest.greetingservice.GreetingServiceClientConfig;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.test.context.TestPropertySource;

import static no.catenda.authz.infrastructure.rest.IntegrationTestInfraRestTestParent.WIREMOCK_PORT;

/**
 * Parent class for all integration tests related to external HTTP/REST APIs.
 * Starts all expected database infrastructure and application context SLICE related to it.
 * Thanks to reusing it, there will be no context refresh/reload between the tests, which makes them faster to execute.
 */
@SpringBootTest(classes = {
    GreetingServiceClientConfig.class,
    FeignAutoConfiguration.class,
    HttpMessageConvertersAutoConfiguration.class
})
@TestPropertySource(properties = {
    "infrastructure.rest.greeting-service.base-url=http://localhost:" + WIREMOCK_PORT
})
@Tag("integration-infra-rest")
public class IntegrationTestInfraRestTestParent {

  final static int WIREMOCK_PORT = 8054;

  /**
   * WireMock server with custom response transformer that adds "Connection: close" header to all responses.
   * This header prevents keeping active connections on the client side, eliminating the risk of unexpected test results
   * and having problems with closing down the server, especially when a lot of HTTP requests are generated in a short time.
   */
  protected static WireMockServer externalApiMock = new WireMockServer(WireMockConfiguration.options()
      .port(WIREMOCK_PORT)
      .extensions(new WiremockExtensionAddConnectionCloseHeader())
      //remove below commentary to get in-detail wiremock console logs
//      .notifier(new ConsoleNotifier(true))
  );

  @Autowired
  protected GreetingProvider greetingServiceCli;

  @BeforeAll
  static void startWireMockServer() {
    externalApiMock.start();
  }

  @AfterAll
  static void stopWireMockServer() {
    externalApiMock.stop();
  }

  @BeforeEach
  void resetBeforeEachTest(){
    externalApiMock.resetAll();
  }
}
