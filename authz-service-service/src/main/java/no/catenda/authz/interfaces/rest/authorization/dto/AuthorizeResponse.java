package no.catenda.authz.interfaces.rest.authorization.dto;

import java.util.List;
import java.util.Map;

public record AuthorizeResponse(MemberInfoDto member, List<String> teams, Map<String, Boolean> grants) {
}
