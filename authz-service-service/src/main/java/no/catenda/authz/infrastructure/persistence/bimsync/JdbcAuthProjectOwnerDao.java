package no.catenda.authz.infrastructure.persistence.bimsync;

import java.util.List;
import java.util.Optional;
import no.catenda.authz.domain.authorization.port.AuthProjectOwnerDao;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class JdbcAuthProjectOwnerDao implements AuthProjectOwnerDao {

    private static final String SQL_FIND_ORG_OWNER_USER_ID = """
        SELECT u.id FROM project_member pm
        JOIN project p ON p.id = pm.project_id
        JOIN user u ON u.id = pm.user_id
        WHERE p.ref = ? AND pm.role = 'OWNER' AND pm.deleted = 'FALSE' AND u.type = 'ORGANIZATION'
        LIMIT 1
        """;

    private static final String SQL_IS_ORG_MEMBER_WITH_ROLE = """
        SELECT COUNT(*) FROM organization_member om
        WHERE om.organization_id = ?
          AND om.user_id = (SELECT id FROM user WHERE ref = ? LIMIT 1)
          AND om.role = ?
        """;

    private final JdbcTemplate jdbcTemplate;

    JdbcAuthProjectOwnerDao(@Qualifier("bimsyncJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Integer> findOrganizationOwnerUserId(String projectRef) {
        List<Integer> results = jdbcTemplate.query(
            SQL_FIND_ORG_OWNER_USER_ID,
            (rs, rowNum) -> rs.getInt("id"),
            projectRef
        );
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public boolean isOrgMemberWithRole(int orgUserId, String userRef, String role) {
        Integer count = jdbcTemplate.queryForObject(
            SQL_IS_ORG_MEMBER_WITH_ROLE,
            Integer.class,
            orgUserId, userRef, role
        );
        return count != null && count > 0;
    }
}
