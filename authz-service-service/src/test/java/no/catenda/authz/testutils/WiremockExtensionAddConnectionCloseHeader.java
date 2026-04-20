package no.catenda.authz.testutils;

import com.github.tomakehurst.wiremock.client.ResponseDefinitionBuilder;
import com.github.tomakehurst.wiremock.common.FileSource;
import com.github.tomakehurst.wiremock.extension.Parameters;
import com.github.tomakehurst.wiremock.extension.ResponseDefinitionTransformer;
import com.github.tomakehurst.wiremock.http.Request;
import com.github.tomakehurst.wiremock.http.ResponseDefinition;
import org.springframework.http.HttpHeaders;

/**
 * WireMock extension that adds "Connection: close" header to all responses.
 * This header prevents keeping active connections on the client side, eliminating the risk of unexpected test results
 * and having problems with closing down the server, especially when a lot of HTTP requests are generated in a short time.
 */
public class WiremockExtensionAddConnectionCloseHeader extends ResponseDefinitionTransformer {

  @Override
  public String getName() {
    return "close-http-connection-header-transformer";
  }

  /**
   * Add "Connection: close" header to all responses, as a hint to clients.
   */
  @Override
  public ResponseDefinition transform(Request request, ResponseDefinition responseDefinition,
      FileSource fileSource, Parameters parameters) {
    return ResponseDefinitionBuilder
        .like(responseDefinition)
        .withHeader(HttpHeaders.CONNECTION, "close")
        .build();
  }
}
