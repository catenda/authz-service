package no.catenda.authz.domain.authorization;

public record AclUserRecord(String userRef, boolean read, boolean write, boolean editAcl) {
}
