package no.catenda.authz.domain.authorization;

public sealed interface AclAuthorizeResult permits AclAuthorizeResult.Denied, AclAuthorizeResult.Granted {

    record Denied(AuthorizationDeniedReason reason) implements AclAuthorizeResult {
    }

    record Granted() implements AclAuthorizeResult {
    }
}
