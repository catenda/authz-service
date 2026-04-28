package no.catenda.authz.interfaces.rest.authorization.dto;

public record AclAuthorizeRequest(String userId, String clientRef, AclCollectionDto aclCollection,
    String aclId, String requiredScope, boolean isItemOwner) {
}
