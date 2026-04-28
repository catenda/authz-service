package no.catenda.authz.domain.authorization;

import java.util.List;
import java.util.Map;

public sealed interface AuthorizeResult permits AuthorizeResult.Denied, AuthorizeResult.Granted {

    record Denied(AuthorizationDeniedReason reason) implements AuthorizeResult {
    }

    record Granted(MemberRecord member, List<String> teamRefs, Map<String, Boolean> grants) implements AuthorizeResult {
    }
}
