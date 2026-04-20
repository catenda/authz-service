package no.catenda.authz.testutils;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import java.security.KeyPair;
import java.security.interfaces.RSAPublicKey;
import java.util.List;
import org.junit.jupiter.api.Test;

public class JwtUtilsTest {

    @Test
    void test() throws Exception {
        KeyPair keyPair = PemKeyUtils.generateKeyPair();

        String issuer = "http://test-issuer";
        String token = JwtUtils.jwtSignedWith(
                keyPair,
                "user123",
                "John Doe",
                List.of("oidc email"), issuer
        );

        System.out.println("Generated JWT:");
        System.out.println(token);

        // 3. Signature verification (uses only public key)
        JWTVerifier verifier = JWT.require(Algorithm.RSA256((RSAPublicKey) keyPair.getPublic(), null))
                .withIssuer(issuer)
                .build();

        DecodedJWT decoded = verifier.verify(token);

        System.out.println("\nToken is valid.");
        System.out.println("Subject: " + decoded.getSubject());
        System.out.println("Role: " + decoded.getClaim("role").asString());
    }
}
