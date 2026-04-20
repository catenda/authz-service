package no.catenda.authz.testutils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import java.security.KeyPair;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.util.Date;
import java.util.List;
import lombok.experimental.UtilityClass;

@UtilityClass
public class JwtUtils {

  public static String jwtSignedWith(KeyPair kp, String sub, String preferredUsername,
      List<String> scopes,
      String issuer) {
    var algorithm = Algorithm.RSA256((RSAPublicKey) kp.getPublic(),
        (RSAPrivateKey) kp.getPrivate());
    var jwt = JWT.create()
        .withIssuer(issuer)
        .withSubject(sub)
        .withIssuedAt(new Date())
        .withExpiresAt(new Date(System.currentTimeMillis() + 60000)); // 1 minute
    if (preferredUsername != null) {
      jwt.withClaim("preferred_username", preferredUsername);
    }
    if (scopes != null) {
      jwt.withClaim("scope", String.join(" ", scopes));
    }

    return jwt.sign(algorithm);
  }
}

