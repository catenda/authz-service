package no.catenda.authz.domain.authorization.port;

import java.util.List;
import java.util.Optional;
import no.catenda.authz.domain.authorization.AclScope;
import no.catenda.authz.domain.authorization.AclType;

public interface AuthAclDao {

    Optional<AclScope> getScopeNonAdmin(String projectRef, String collectionRef, AclType aclType,
        int aclId, String userRef, List<String> teamRefs, boolean isItemOwner);
}
