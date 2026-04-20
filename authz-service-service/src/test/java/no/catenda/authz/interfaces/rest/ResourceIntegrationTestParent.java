package no.catenda.authz.interfaces.rest;

import no.catenda.authz.domain.main.MainService;
import no.catenda.authz.interfaces.rest.main.MainResource;
import no.catenda.authz.testutils.SecurityUtils;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.oauth2.server.resource.autoconfigure.servlet.TrickToRegisterSpringSecurityPackagePrivateClass;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Parent class for all integration tests related to REST API intergaces layer.
 * Starts all expected REST API Spring resources and support (only the SLICE related to it).
 * Thanks to reusing it, there will be no context refresh/reload between the tests, which makes them faster to execute.
 */
@WebMvcTest
//Important annotation that disables auto-scan and package scanning for @SpringBootApplication
//Therefore it enables test-slicing and focus only on web layer and its security
@ContextConfiguration(classes = {
    //due to disabled auto-scan, one required security config class won't be automatically (OAuth2ResourceServerJwtConfiguration.class)
    //as it is package-private, it needs to be registered manually.
    //otherwise JwtDecoder required bean won't be created and security configuration will fail to start
    TrickToRegisterSpringSecurityPackagePrivateClass.class,
    //register required web-layer configuration as auto-scan is disabled
    ResourceServerConfig.class,
    //add special test-resource (/controller) to be able to verify that exception mapper is working
    ResourceExceptionHandlerTest.ControllerExceptionThrowingResource.class
})
@ActiveProfiles(profiles = {"integration-int-rest-api"})
@Tag("integration-int-rest-api")
public class ResourceIntegrationTestParent {

  @Autowired
  protected MockMvc mockMvc;

  @MockitoBean
  protected MainService mainServiceMock;

  //important - in order for the securityUtils to be able to generate valid JWT tokens (acceptable by API security),
  //same keys have to be used as in the started spring security context
  //make sure align them with applied trough configuration to started spring-context
  protected SecurityUtils securityUtils = new SecurityUtils(
      "/keys/local-public.pem",
      "/keys/local-private.pem"
  );
}