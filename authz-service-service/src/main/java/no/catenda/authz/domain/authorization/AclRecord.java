package no.catenda.authz.domain.authorization;

public record AclRecord(boolean othersRead, boolean othersWrite, boolean othersEditAcl,
    boolean ownersRead, boolean ownersWrite, boolean ownersEditAcl) {
}
