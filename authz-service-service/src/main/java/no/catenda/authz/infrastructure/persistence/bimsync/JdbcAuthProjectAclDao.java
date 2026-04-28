package no.catenda.authz.infrastructure.persistence.bimsync;

import java.util.List;
import java.util.Optional;
import no.catenda.authz.domain.authorization.ProjectAclType;
import no.catenda.authz.domain.authorization.port.AuthProjectAclDao;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class JdbcAuthProjectAclDao implements AuthProjectAclDao {

    private static final String SQL_FIND_ACL_ID = """
        SELECT acl_id FROM project_acl_setting WHERE project_ref = ? AND acl_type = ? LIMIT 1
        """;

    private final JdbcTemplate jdbcTemplate;

    JdbcAuthProjectAclDao(@Qualifier("bimsyncJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Integer> findAclId(String projectRef, ProjectAclType aclType) {
        List<Integer> results = jdbcTemplate.query(
            SQL_FIND_ACL_ID,
            (rs, rowNum) -> {
                int aclId = rs.getInt("acl_id");
                return rs.wasNull() ? null : aclId;
            },
            projectRef, aclType.toDbValue()
        );
        Integer value = results.isEmpty() ? null : results.get(0);
        if (value == null || value == 0) {
            return Optional.empty();
        }
        return Optional.of(value);
    }
}
