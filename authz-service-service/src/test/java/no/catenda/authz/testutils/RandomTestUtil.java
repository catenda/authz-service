package no.catenda.authz.testutils;

import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

@UtilityClass
@Slf4j
@SuppressWarnings("unised")
public class RandomTestUtil {

  private static final int DEFAULT_MAX_STRING = 10;

  private static final Random RAND;

  // Initialize the random seed once per JVM run, and log it for reproducibility of test runs.
  // If your tests do fail due to randomization, you can use the logged seed to reproduce the same sequence of random values.
  static {
    long seed = Math.abs((new Random()).nextLong());
    RAND = new Random(seed);
    log.warn("Tests - using randomization seed: {}", seed);
  }

  public static boolean randomBoolean() {
    return RAND.nextBoolean();
  }

  public static int randomInt() {
    return RAND.nextInt();
  }

  public static int randomIntPositive() {
    return Math.abs(randomInt());
  }

  public static int randomInt(int bound) {
    return RAND.nextInt(bound);
  }

  public static int randomIntPositive(int bound) {
    return Math.abs(randomInt(bound));
  }

  public static long randomLong() {
    return RAND.nextLong();
  }

  public static long randomLongPositive() {
    return Math.abs(randomLong());
  }

  public static long randomLong(long bound) {
    return RAND.nextLong(bound);
  }

  public static long randomLongPositive(long bound) {
    return Math.abs(randomLong(bound));
  }

  public static String randomAlphanumericString() {
    return randomAlphanumericString(DEFAULT_MAX_STRING);
  }

  public static String randomAlphanumericString(int charCount) {
    return RandomStringUtils.randomAlphanumeric(charCount);
  }

  public static String randomAlphanumericString(int minChars, int maxChars) {
    return RandomStringUtils.randomAlphanumeric(minChars, maxChars);
  }

  public static Instant randomFutureTimestamp() {
    return Instant.now().plusSeconds(randomIntPositive(365 * 24 * 3600)); // up to 1 year in the future
  }

  public static Instant randomPastTimestamp() {
    return Instant.now().minusSeconds(randomIntPositive(365 * 24 * 3600)); // up to 1 year in the past
  }

  public static Instant randomTimestamp() {
    return randomBoolean()
        ? randomFutureTimestamp()
        : randomPastTimestamp();
  }

  public static <T> T randomArrayElement(T ... values){
    if(values == null || values.length == 0){
      throw new IllegalArgumentException("Tests - random array value - must provide at least one value to choose from");
    }
    return values[randomIntPositive(values.length)];
  }

  public static <T> T randomColElement(Collection<T> values){
    if(values == null || values.isEmpty()){
      throw new IllegalArgumentException("Tests - random collection value - must provide at least one value to choose from");
    }
    List<T> valueList = values.stream().toList();

    return valueList.stream()
        .skip((int)(valueList.size() * RAND.nextDouble()))
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("Tests - failed to select random element, this should never happen"));
  }

  public static <T extends Enum<T>> T randomEnum(Class<T> enumClass) {
    T[] values = enumClass.getEnumConstants();
    return values[randomIntPositive(values.length)];
  }

  public static <T extends Enum<T>> T randomEnumOtherThan(T ... exclude){
    if(exclude == null || exclude.length == 0){
      throw new IllegalArgumentException("Tests - must exclude at least one enum value");
    }

    List<T> enumValues = new ArrayList<>(Stream.of(exclude[0].getDeclaringClass().getEnumConstants()).toList());

    Arrays.stream(exclude)
        .forEach(enumValues::remove);

    if(enumValues.isEmpty()){
      throw new IllegalArgumentException("Tests - after removing expected enum values (%s) no more values are available.".formatted(Arrays.stream(exclude).toList()));
    }
    return randomColElement(enumValues);
  }
}
