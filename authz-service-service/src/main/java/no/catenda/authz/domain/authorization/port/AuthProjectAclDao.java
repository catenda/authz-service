package no.catenda.authz.domain.authorization.port;

import java.util.Optional;
import no.catenda.authz.domain.authorization.ProjectAclType;

public interface AuthProjectAclDao {

    Optional<Integer> findAclId(String projectRef, ProjectAclType aclType);
}
