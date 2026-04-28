package no.catenda.authz.domain.authorization;

public record MemberRecord(String role, String aggregatedRole, String clientRef, boolean memberDeleted, boolean userDeleted) {
}
