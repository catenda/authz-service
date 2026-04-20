package no.catenda.authz.testutils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PemKeyUtils {

  @SneakyThrows
  public static KeyPair generateKeyPair() {
    KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
    keyGen.initialize(2048);
    return keyGen.generateKeyPair();
  }

  @SneakyThrows
  public static KeyPair loadKeyPair(Path privatePem, Path publicPem) {
    try (var privateIs = Files.newInputStream(privatePem); var publicIs = Files.newInputStream(publicPem)) {
      return loadKeyPair(publicIs, privateIs);
    }
  }

  @SneakyThrows
  public static KeyPair loadKeyPair(InputStream publicIs, InputStream privateIs) {
    return new KeyPair(loadPublicKey(publicIs), loadPrivateKey(privateIs));
  }

  @SneakyThrows
  private static PrivateKey loadPrivateKey(Path privatePem) {
    try (InputStream inputStream = Files.newInputStream(privatePem)) {
      return loadPrivateKey(inputStream);
    }
  }

  @SneakyThrows
  public static PrivateKey loadPrivateKey(InputStream inputStream) {
    String pem = new String(inputStream.readAllBytes())
        .replace("-----BEGIN PRIVATE KEY-----", "")
        .replace("-----END PRIVATE KEY-----", "")
        .replaceAll("\\s", "");

    byte[] der = Base64.getDecoder().decode(pem);
    PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(der);
    KeyFactory kf = KeyFactory.getInstance("RSA");
    return kf.generatePrivate(spec);
  }

  @SneakyThrows
  public static PublicKey loadPublicKey(Path publicPem) {
    try (var is = Files.newInputStream(publicPem)) {
      return loadPublicKey(is);
    }
  }

  @SneakyThrows
  private static PublicKey loadPublicKey(InputStream input) {
    String pem = new String(input.readAllBytes())
        .replace("-----BEGIN PUBLIC KEY-----", "")
        .replace("-----END PUBLIC KEY-----", "")
        .replaceAll("\\s", "");

    byte[] der = Base64.getDecoder().decode(pem);
    X509EncodedKeySpec spec = new X509EncodedKeySpec(der);
    KeyFactory kf = KeyFactory.getInstance("RSA");
    return kf.generatePublic(spec);
  }

  public static void writePrivateKeyPem(PrivateKey privateKey, Path file)
      throws IOException, GeneralSecurityException {
    // PKCS#8 DER -> PEM
    PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(privateKey.getEncoded());
    String b64 = Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(spec.getEncoded());
    String pem = "-----BEGIN PRIVATE KEY-----\n" + b64 + "\n-----END PRIVATE KEY-----\n";
    Files.writeString(file, pem);
  }

  public static void writePublicKeyPem(PublicKey publicKey, Path file) throws IOException {
    X509EncodedKeySpec spec = new X509EncodedKeySpec(publicKey.getEncoded());
    String b64 = Base64.getMimeEncoder(64, new byte[]{'\n'}).encodeToString(spec.getEncoded());
    String pem = "-----BEGIN PUBLIC KEY-----\n" + b64 + "\n-----END PUBLIC KEY-----\n";
    Files.writeString(file, pem);
  }
}