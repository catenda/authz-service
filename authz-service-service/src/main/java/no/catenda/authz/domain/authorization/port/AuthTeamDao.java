package no.catenda.authz.domain.authorization.port;

import java.util.List;

public interface AuthTeamDao {

    List<String> findTeamRefsForUserInProject(String projectRef, String userRef);
}
