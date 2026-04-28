package no.catenda.authz.interfaces.rest.authorization.dto;

public record MemberInfoDto(String role, String aggregatedRole, boolean deleted, String clientRef) {
}
