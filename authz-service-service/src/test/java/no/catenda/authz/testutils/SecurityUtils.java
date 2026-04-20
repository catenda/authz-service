package no.catenda.authz.testutils;

import java.security.KeyPair;
import java.util.List;
import lombok.SneakyThrows;

public class SecurityUtils {

  public final String DEFAULT_SUB = "user-123";
  public final String DEFAULT_PREFERRED_USERNAME = "John";

  public final KeyPair validKeyPair;

  public SecurityUtils(String publicKeyClasspathLocation, String validPrivateKeyClasspathLocation) {
    this.validKeyPair = PemKeyUtils.loadKeyPair(
        getClass().getResourceAsStream(publicKeyClasspathLocation),
        getClass().getResourceAsStream(validPrivateKeyClasspathLocation)
    );
  }

  @SneakyThrows
  public String createValidJWT() {
    return createValidJWT(DEFAULT_PREFERRED_USERNAME, DEFAULT_SUB);
  }

  @SneakyThrows
  public String createValidJWT(String preferredUsername) {
    return createValidJWT(preferredUsername, DEFAULT_SUB);
  }

  @SneakyThrows
  public String createValidJWT(String preferredUsername, String sub) {
    return JwtUtils.jwtSignedWith(validKeyPair, sub, preferredUsername, List.of("read"),
        "http://test-issuer");
  }

  public String createInvalidJWT() throws Exception {
    var invalidPair = PemKeyUtils.generateKeyPair();
    ///PemKeyUtils.writePublicKeyPem(invalidPair.getPublic(), Files.createTempFile("public-", ".pem"));
    return JwtUtils.jwtSignedWith(invalidPair, "user-999", "intruder", List.of("read"),
        "http://test-issuer");
  }
}