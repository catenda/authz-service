package no.catenda.authz.testutils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

class RandomTestUtilTest {

  @Test
  void randomArrayElement__should_throw_exception__when_null_array() {
    assertThatThrownBy(() -> RandomTestUtil.randomArrayElement(null))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Tests - random array value - must provide at least one value to choose from");
  }

  @Test
  void randomArrayElement__should_throw_exception__when_empty_array() {
    assertThatThrownBy(() -> RandomTestUtil.randomArrayElement(new String[0]))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Tests - random array value - must provide at least one value to choose from");
  }

  @Test
  void randomArrayElement_should_return_values_from_given_array_case_1() {
    assertThat(RandomTestUtil.randomArrayElement("a"))
        .isIn("a");
  }

  @Test
  void randomArrayElement_should_return_values_from_given_array_case_2() {
    assertThat(RandomTestUtil.randomArrayElement("a", "b", "c"))
        .isIn("a", "b", "c");
  }

  @ParameterizedTest
  @NullAndEmptySource
  void randomColElement__should_throw_exception__when_null_or_empty(List<String> nullOrEmptyList) {
    assertThatThrownBy(() -> RandomTestUtil.randomColElement(nullOrEmptyList))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Tests - random collection value - must provide at least one value to choose from");
  }

  @Test
  void randomColElement_should_return_values_from_given_collection_case_1() {
    assertThat(RandomTestUtil.randomColElement(List.of("a")))
        .isIn("a");
  }

  @Test
  void randomColElement_should_return_values_from_given_collection_case_2() {
    assertThat(RandomTestUtil.randomColElement(List.of("a", "b", "c")))
        .isIn("a", "b", "c");
  }


  @Test
  void randomEnum_should_return_value() {
    assertThat(RandomTestUtil.randomEnum(TestEnum1.class))
        .isIn(TestEnum1.A, TestEnum1.B, TestEnum1.C);
  }

  @Test
  void randomEnumOtherThan_should_return_value_not_from_excluded_list__case1() {
    assertThat(RandomTestUtil.randomEnumOtherThan(TestEnum1.A))
        .isIn(TestEnum1.B, TestEnum1.C);
  }

  @Test
  void randomEnumOtherThan_should_return_value_not_from_excluded_list__case2() {
    assertThat(RandomTestUtil.randomEnumOtherThan(TestEnum1.A, TestEnum1.B))
        .isIn(TestEnum1.C);
  }

  @Test
  void randomEnumOtherThan_should_throw_exception__when_all_values_were_excluded() {
    assertThatThrownBy(() -> RandomTestUtil.randomEnumOtherThan(TestEnum1.A, TestEnum1.B, TestEnum1.C))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Tests - after removing expected enum values")
        .hasMessageContaining("no more values are available.");
  }

  private enum TestEnum1 {
    A, B, C
  }
}