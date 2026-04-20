package no.catenda.authz.interfaces.rest.main;

import no.catenda.authz.domain.main.MainService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
public class MainResource {

  public static final String PATH_GET_MAIN_ENTITY = "/main";

  private final MainService domain;

  @Operation(
      operationId = "getMainEntity",
      tags = { "main-resource" },
      responses = {
          @ApiResponse(responseCode = "200", description = "OK", content = {
              @Content(mediaType = "application/json", schema = @Schema(implementation = MainResponseDto.class))
          })
      }
  )
  @RequestMapping(
      method = RequestMethod.GET,
      value = PATH_GET_MAIN_ENTITY,
      produces = { "application/json" }
  )
  public ResponseEntity<MainResponseDto> getMainEntity() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    Jwt jwt = (Jwt) authentication.getPrincipal();

    String username = jwt.hasClaim("preferred_username")
        ? jwt.getClaimAsString("preferred_username")
        : jwt.getClaimAsString("sub");

    var mainEntity = domain.findOrCreateIfNotExisting(username);

    return ResponseEntity.ok(
        MainResponseDto.createFrom(mainEntity));
  }
}