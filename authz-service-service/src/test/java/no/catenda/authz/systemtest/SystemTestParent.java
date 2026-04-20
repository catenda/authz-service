package no.catenda.authz.systemtest;

import static no.catenda.authz.SharedContainers.POSTGRES;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import io.restassured.RestAssured;
import no.catenda.authz.Application;
import no.catenda.authz.infrastructure.persistence.repository.MainEntityRepositorySpringData;
import no.catenda.authz.systemtest.ExternalApiMock.GreetingService;
import no.catenda.authz.testutils.SecurityUtils;
import no.catenda.authz.testutils.WiremockExtensionAddConnectionCloseHeader;
import no.catenda.authz.utils.DefaultObjectMapperFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.TestPropertySource;

/**
 * Parent class for all system tests.
 * Starts all expected infrastructure and whole application context.
 * Thanks to reusing it, there will be no context refresh/reload between the tests, which makes them faster to execute.
 */
@SpringBootTest(classes = {Application.class}, webEnvironment = RANDOM_PORT)
@ActiveProfiles(profiles = {"system"})
@TestPropertySource(properties = {
    "infrastructure.rest.greeting-service.base-url=http://localhost:" + SystemTestParent.WIREMOCK_PORT
})
@Tag("system")
class SystemTestParent {
  final static int WIREMOCK_PORT = 8055;

  //run containers before whole context starts
  static {
    POSTGRES.start();
  }

  @Autowired
  protected MainEntityRepositorySpringData mainEntityRepo;

  //important - in order for the securityUtils to be able to generate valid JWT tokens (acceptable by API security),
  //same keys have to be used as in the started spring security context
  //make sure align them with applied trough configuration to started spring-context
  protected SecurityUtils securityUtils = new SecurityUtils(
      "/keys/local-public.pem",
      "/keys/local-private.pem"
  );

  protected TestApiClient.MainResourceCli apiCliMain = new TestApiClient.MainResourceCli(
      DefaultObjectMapperFactory.create(),
      securityUtils::createValidJWT
  );

  /**
   * WireMock server with custom response transformer that adds "Connection: close" header to all responses.
   * This header prevents keeping active connections on the client side, eliminating the risk of unexpected test results
   * and having problems with closing down the server, especially when a lot of HTTP requests are generated in a short time.
   */
  private static WireMockServer externalApiMock = new WireMockServer(WireMockConfiguration.options()
      .port(WIREMOCK_PORT)
      .extensions(new WiremockExtensionAddConnectionCloseHeader())
      //remove below commentary to get in-detail wiremock console logs
//      .notifier(new ConsoleNotifier(true))
  );

  protected GreetingService greetingServiceMock = new GreetingService(externalApiMock);

  @BeforeAll
  static void pointRestAssuredToCorrectPort(@LocalServerPort int randomizedPort){
    RestAssured.port = randomizedPort;
  }

  @AfterEach
  void deleteEntitiesAfterEachTest() {
    mainEntityRepo.deleteAll();
  }

  @DynamicPropertySource
  static void startPostgresAndSetConfigPropertyToRandomizedMappedPort(DynamicPropertyRegistry r) {
    r.add("system_test.postgres.randomized_port", () -> POSTGRES.getMappedPort(5432));
  }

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