package no.catenda.authz.utils;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.SneakyThrows;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

class DefaultObjectMapperFactoryTest {

  //subject
  final ObjectMapper defaultObjectMapper = DefaultObjectMapperFactory.create();

  @SneakyThrows
  @Test
  void writeValueAsString__should_serialize_zonedDatetime_as_String() {
    //given
    var zdt = ZonedDateTime.of(2025, 6, 21, 1, 1, 1, 1, ZoneId.of("UTC"));

    //expect
    assertThat(defaultObjectMapper.writeValueAsString(zdt))
        .isEqualTo("\"2025-06-21T01:01:01.000000001Z\"");
  }

  @SneakyThrows
  @Test
  void writeValueAsString__should_serialize_localDatetime_as_String() {
    //given
    var zdt = LocalDateTime.of(2025, 6, 21, 1, 1, 1, 1);

    //expect
    assertThat(defaultObjectMapper.writeValueAsString(zdt))
        .isEqualTo("\"2025-06-21T01:01:01.000000001\"");
  }
}
