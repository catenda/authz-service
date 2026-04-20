package no.catenda.authz.testutils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import lombok.experimental.UtilityClass;

@UtilityClass
public class RsaKeyGenerator {

    public static void main(String[] args) throws Exception {
        Path outDir = Path.of(args.length > 0 ? args[0] : "config/keys");
        Files.createDirectories(outDir);
        Path privatePem = outDir.resolve("private.pem");
        Path publicPem = outDir.resolve("public.pem");

        KeyPair kp = PemKeyUtils.generateKeyPair();
        PemKeyUtils.writePrivateKeyPem(kp.getPrivate(), privatePem);
        PemKeyUtils.writePublicKeyPem(kp.getPublic(), publicPem);

        System.out.println("Generated:");
        System.out.println("  " + privatePem.toAbsolutePath());
        System.out.println("  " + publicPem.toAbsolutePath());
    }

}
