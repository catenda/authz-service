package no.catenda.authz.interfaces.rest;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@ControllerAdvice
@Slf4j
class ResourceExceptionHandler extends ResponseEntityExceptionHandler {

  @ExceptionHandler(RuntimeException.class)
  ResponseEntity<ErrorDto> handleRuntimeException(RuntimeException ex) {
    log.error("Exception occurred: {}", ex.getMessage(), ex);
    return ResponseEntity
        .status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(ErrorDto.createFrom(ex));
  }

  @ExceptionHandler(IllegalStateException.class)
  ResponseEntity<ErrorDto> handleIllegalStateException(RuntimeException ex) {
    log.error("Exception occurred: {}", ex.getMessage(), ex);
    return ResponseEntity
        .status(HttpStatus.INTERNAL_SERVER_ERROR)
        .body(ErrorDto.createFrom(ex));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  ResponseEntity<ErrorDto> handleIllegalArgumentException(RuntimeException ex) {
    log.error("Exception occurred: {}", ex.getMessage(), ex);
    return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(ErrorDto.createFrom(ex));
  }

  private static class ErrorDto {
    public String details;

    public ErrorDto(String details) {
      this.details = details;
    }

    static ErrorDto createFrom(Exception ex) {
      return new ErrorDto("An unexpected error occurred: " + ex.getMessage());
    }
  }
}
