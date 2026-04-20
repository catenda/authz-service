package no.catenda.authz.utils.calendar;

import java.time.Instant;
import org.springframework.stereotype.Component;

@Component
class LocalCalendarService implements CalendarService {

  @Override
  public Instant getNow() {
    return Instant.now();
  }
}
