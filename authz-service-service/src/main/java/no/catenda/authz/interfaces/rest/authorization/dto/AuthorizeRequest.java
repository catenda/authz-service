package no.catenda.authz.interfaces.rest.authorization.dto;

import java.util.List;

public record AuthorizeRequest(String userId, String clientRef, List<String> permissions) {
}
