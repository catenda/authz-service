package no.catenda.authz.domain.authorization.port;

import java.util.Optional;

public interface AuthProjectOwnerDao {

    Optional<Integer> findOrganizationOwnerUserId(String projectRef);

    boolean isOrgMemberWithRole(int orgUserId, String userRef, String role);
}
