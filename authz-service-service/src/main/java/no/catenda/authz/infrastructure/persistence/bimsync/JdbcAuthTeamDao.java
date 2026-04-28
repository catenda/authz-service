package no.catenda.authz.infrastructure.persistence.bimsync;

import java.util.List;
import no.catenda.authz.domain.authorization.port.AuthTeamDao;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class JdbcAuthTeamDao implements AuthTeamDao {

    private static final String SQL_FIND_TEAM_REFS = """
        SELECT DISTINCT tm.team_ref
        FROM team_member tm
        JOIN user t ON t.ref = tm.team_ref AND t.deleted = 'FALSE'
        JOIN project_member tpm ON t.id = tpm.user_id
        JOIN project p ON p.id = tpm.project_id
        WHERE tm.user_ref = ? AND p.ref = ? AND tpm.deleted = 'FALSE'
        """;

    private final JdbcTemplate jdbcTemplate;

    JdbcAuthTeamDao(@Qualifier("bimsyncJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<String> findTeamRefsForUserInProject(String projectRef, String userRef) {
        return jdbcTemplate.query(
            SQL_FIND_TEAM_REFS,
            (rs, rowNum) -> rs.getString("team_ref"),
            userRef, projectRef
        );
    }
}
