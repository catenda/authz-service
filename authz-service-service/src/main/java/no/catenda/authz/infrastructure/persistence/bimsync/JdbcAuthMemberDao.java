package no.catenda.authz.infrastructure.persistence.bimsync;

import java.util.List;
import java.util.Optional;
import no.catenda.authz.domain.authorization.MemberRecord;
import no.catenda.authz.domain.authorization.port.AuthMemberDao;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class JdbcAuthMemberDao implements AuthMemberDao {

    private static final String SQL_FIND_MEMBER = """
        SELECT pm.role, pm.aggregated_role, pm.client_ref, pm.deleted AS member_deleted, u.deleted AS user_deleted
        FROM project_member pm
        JOIN project p ON p.id = pm.project_id
        JOIN user u ON u.id = pm.user_id
        WHERE p.ref = ? AND u.ref = ?
        LIMIT 1
        """;

    private final JdbcTemplate jdbcTemplate;

    JdbcAuthMemberDao(@Qualifier("bimsyncJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<MemberRecord> findMember(String projectRef, String userRef) {
        List<MemberRecord> results = jdbcTemplate.query(
            SQL_FIND_MEMBER,
            (rs, rowNum) -> new MemberRecord(
                rs.getString("role"),
                rs.getString("aggregated_role"),
                rs.getString("client_ref"),
                "TRUE".equalsIgnoreCase(rs.getString("member_deleted")),
                "TRUE".equalsIgnoreCase(rs.getString("user_deleted"))
            ),
            projectRef, userRef
        );
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }
}
