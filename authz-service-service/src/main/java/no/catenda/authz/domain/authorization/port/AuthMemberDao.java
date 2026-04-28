package no.catenda.authz.domain.authorization.port;

import java.util.Optional;
import no.catenda.authz.domain.authorization.MemberRecord;

public interface AuthMemberDao {

    Optional<MemberRecord> findMember(String projectRef, String userRef);
}
