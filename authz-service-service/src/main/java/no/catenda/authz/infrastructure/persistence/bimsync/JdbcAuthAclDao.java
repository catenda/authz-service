package no.catenda.authz.infrastructure.persistence.bimsync;

import java.util.List;
import java.util.Optional;
import no.catenda.authz.domain.authorization.AclRecord;
import no.catenda.authz.domain.authorization.AclScope;
import no.catenda.authz.domain.authorization.AclType;
import no.catenda.authz.domain.authorization.AclUserRecord;
import no.catenda.authz.domain.authorization.port.AuthAclDao;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
class JdbcAuthAclDao implements AuthAclDao {

    private static final String SQL_FIND_ACL = """
        SELECT others_read, others_write, others_edit_acl, owners_read, owners_write, owners_edit_acl
        FROM acl
        WHERE id = ? AND project_ref = ? AND collection_ref = ? AND type = ? AND inactive = FALSE
        LIMIT 1
        """;

    private static final String SQL_FIND_ACL_USERS = """
        SELECT user_ref, `read`, `write`, edit_acl
        FROM acl_user
        WHERE acl_id = ?
        """;

    private final JdbcTemplate jdbcTemplate;

    JdbcAuthAclDao(@Qualifier("bimsyncJdbcTemplate") JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<AclScope> getScopeNonAdmin(String projectRef, String collectionRef, AclType aclType,
        int aclId, String userRef, List<String> teamRefs, boolean isItemOwner) {

        List<AclRecord> aclResults = jdbcTemplate.query(
            SQL_FIND_ACL,
            (rs, rowNum) -> new AclRecord(
                "TRUE".equalsIgnoreCase(rs.getString("others_read")),
                "TRUE".equalsIgnoreCase(rs.getString("others_write")),
                "TRUE".equalsIgnoreCase(rs.getString("others_edit_acl")),
                "TRUE".equalsIgnoreCase(rs.getString("owners_read")),
                "TRUE".equalsIgnoreCase(rs.getString("owners_write")),
                "TRUE".equalsIgnoreCase(rs.getString("owners_edit_acl"))
            ),
            aclId, projectRef, collectionRef, aclType.name()
        );

        if (aclResults.isEmpty()) {
            return Optional.empty();
        }
        AclRecord acl = aclResults.get(0);

        List<AclUserRecord> allEntries = jdbcTemplate.query(
            SQL_FIND_ACL_USERS,
            (rs, rowNum) -> new AclUserRecord(
                rs.getString("user_ref"),
                "TRUE".equalsIgnoreCase(rs.getString("read")),
                "TRUE".equalsIgnoreCase(rs.getString("write")),
                "TRUE".equalsIgnoreCase(rs.getString("edit_acl"))
            ),
            aclId
        );

        Optional<AclUserRecord> userEntry = allEntries.stream()
            .filter(e -> userRef.equals(e.userRef()))
            .findFirst();

        AclScope baseScope;
        if (userEntry.isPresent()) {
            baseScope = AclScope.fromFlags(userEntry.get().read(), userEntry.get().write(), userEntry.get().editAcl());
        } else {
            AclScope teamScope = allEntries.stream()
                .filter(e -> teamRefs.contains(e.userRef()))
                .map(e -> AclScope.fromFlags(e.read(), e.write(), e.editAcl()))
                .filter(s -> s != null)
                .reduce(AclScope::max)
                .orElse(null);
            baseScope = (teamScope != null) ? teamScope
                : AclScope.fromFlags(acl.othersRead(), acl.othersWrite(), acl.othersEditAcl());
        }

        if (isItemOwner) {
            AclScope ownersScope = AclScope.fromFlags(acl.ownersRead(), acl.ownersWrite(), acl.ownersEditAcl());
            baseScope = AclScope.max(baseScope, ownersScope);
        }

        return Optional.ofNullable(baseScope);
    }
}
