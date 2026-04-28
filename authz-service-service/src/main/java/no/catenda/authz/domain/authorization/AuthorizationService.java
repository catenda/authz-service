package no.catenda.authz.domain.authorization;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import no.catenda.authz.domain.authorization.port.AuthAclDao;
import no.catenda.authz.domain.authorization.port.AuthMemberDao;
import no.catenda.authz.domain.authorization.port.AuthProjectAclDao;
import no.catenda.authz.domain.authorization.port.AuthProjectOwnerDao;
import no.catenda.authz.domain.authorization.port.AuthTeamDao;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthorizationService {

    private final AuthMemberDao memberDao;
    private final AuthTeamDao teamDao;
    private final AuthProjectAclDao projectAclDao;
    private final AuthAclDao aclDao;
    private final AuthProjectOwnerDao projectOwnerDao;

    public AuthorizeResult authorize(String projectRef, String userRef, String clientRef, List<String> permissions) {
        Optional<MemberRecord> memberOpt = memberDao.findMember(projectRef, userRef);
        if (memberOpt.isEmpty()) {
            return new AuthorizeResult.Denied(AuthorizationDeniedReason.NOT_MEMBER);
        }
        MemberRecord member = memberOpt.get();
        if (member.userDeleted()) {
            return new AuthorizeResult.Denied(AuthorizationDeniedReason.DELETED_USER);
        }
        if (member.memberDeleted()) {
            return new AuthorizeResult.Denied(AuthorizationDeniedReason.DELETED_MEMBER);
        }
        if (member.clientRef() != null && (clientRef == null || !clientRef.equals(member.clientRef()))) {
            return new AuthorizeResult.Denied(AuthorizationDeniedReason.CLIENT_SCOPED_OUT);
        }

        List<String> teamRefs = teamDao.findTeamRefsForUserInProject(projectRef, userRef);
        ProjectRole aggregatedRole = ProjectRole.valueOf(member.aggregatedRole());

        Map<String, Boolean> grants = new LinkedHashMap<>();
        for (String permission : permissions) {
            boolean granted;
            try {
                granted = hasPermission(projectRef, userRef, aggregatedRole, teamRefs,
                    ProjectPermission.valueOf(permission), false);
            } catch (IllegalArgumentException e) {
                granted = false;
            }
            grants.put(permission, granted);
        }
        return new AuthorizeResult.Granted(member, teamRefs, grants);
    }

    public AclAuthorizeResult aclAuthorize(String projectRef, String userRef, String clientRef,
        String collectionRef, String aclTypeStr, String aclIdStr, AclScope requiredScope, boolean isItemOwner) {

        Optional<MemberRecord> memberOpt = memberDao.findMember(projectRef, userRef);
        if (memberOpt.isEmpty()) {
            return new AclAuthorizeResult.Denied(AuthorizationDeniedReason.NOT_MEMBER);
        }
        MemberRecord member = memberOpt.get();
        if (member.userDeleted()) {
            return new AclAuthorizeResult.Denied(AuthorizationDeniedReason.DELETED_USER);
        }
        if (member.memberDeleted()) {
            return new AclAuthorizeResult.Denied(AuthorizationDeniedReason.DELETED_MEMBER);
        }
        if (member.clientRef() != null && (clientRef == null || !clientRef.equals(member.clientRef()))) {
            return new AclAuthorizeResult.Denied(AuthorizationDeniedReason.CLIENT_SCOPED_OUT);
        }

        ProjectRole aggregatedRole = ProjectRole.valueOf(member.aggregatedRole());
        if (aggregatedRole.hasAdminRights()) {
            return new AclAuthorizeResult.Granted();
        }

        List<String> teamRefs = teamDao.findTeamRefsForUserInProject(projectRef, userRef);

        if (aclIdStr == null || aclIdStr.isBlank()) {
            AclScope defaultScope = isItemOwner ? AclScope.EDIT_ACL : AclScope.WRITE;
            return AclScope.hasAccess(requiredScope, defaultScope)
                ? new AclAuthorizeResult.Granted()
                : new AclAuthorizeResult.Denied(null);
        }

        AclType aclType;
        int aclId;
        try {
            aclType = AclType.valueOf(aclTypeStr);
            aclId = Integer.parseInt(aclIdStr);
            // treat 0 same as "no ACL"
            if (aclId == 0) {
                AclScope defaultScope = isItemOwner ? AclScope.EDIT_ACL : AclScope.WRITE;
                return AclScope.hasAccess(requiredScope, defaultScope)
                    ? new AclAuthorizeResult.Granted()
                    : new AclAuthorizeResult.Denied(null);
            }
        } catch (IllegalArgumentException e) {
            return new AclAuthorizeResult.Denied(null);
        }

        Optional<AclScope> grantedScope = aclDao.getScopeNonAdmin(
            projectRef, collectionRef, aclType, aclId, userRef, teamRefs, isItemOwner);
        boolean granted = grantedScope.map(s -> AclScope.hasAccess(requiredScope, s)).orElse(false);
        return granted ? new AclAuthorizeResult.Granted() : new AclAuthorizeResult.Denied(null);
    }

    private boolean hasPermission(String projectRef, String userRef, ProjectRole aggregatedRole,
        List<String> teamRefs, ProjectPermission permission, boolean isItemOwner) {
        return switch (permission) {
            case DOWNLOAD_MODELS, UPLOAD_MODELS, ADD_LIBRARY, VIEW_PROJECT -> true;
            case ADD_MODEL -> checkWriteAcl(projectRef, userRef, aggregatedRole, teamRefs, isItemOwner,
                ProjectAclType.ADD_MODEL, ProjectRole.MEMBER);
            case DELETE_PROJECT, CHANGE_OWNER ->
                aggregatedRole == ProjectRole.OWNER || isOwnerOfOwningOrganization(projectRef, userRef);
            case DELETE_MODEL -> aggregatedRole.hasAdminRights()
                || checkWriteAcl(projectRef, userRef, aggregatedRole, teamRefs, isItemOwner,
                    ProjectAclType.ADD_MODEL, ProjectRole.MEMBER);
            case SET_ROLE, ADD_USER, DELETE_CLASSIFICATION, DELETE_LIBRARY, EDIT_MODEL, EDIT_PROJECT,
                 EDIT_PROJECT_ACL, CREATE_TEAM, REMOVE_USER, REMOVE_TEAM, ADD_TEAM_MEMBER,
                 REMOVE_TEAM_MEMBER, EDIT_OTHERS_LIBRARY, MOVE_ISSUE, BOOKMARK_CREATE_SHARED_URL,
                 ACTIVATE_MEMBERS, ADMIN -> aggregatedRole.hasAdminRights();
            case ACL_ITEM_FULL_ACCESS, DELETE_ISSUE, EDIT_APPROVAL_REQUEST ->
                aggregatedRole.hasAdminRights() || isItemOwner;
            case INVITE_USER -> checkWriteAcl(projectRef, userRef, aggregatedRole, teamRefs, isItemOwner,
                ProjectAclType.INVITE_USER, ProjectRole.ADMIN);
            case VIEW_DRAFTS_FOR_READ_ONLY_DOCUMENTS -> checkAcl(projectRef, userRef, aggregatedRole, teamRefs,
                isItemOwner, ProjectAclType.UPLOAD_DOCUMENT_DRAFTS, ProjectRole.ADMIN, AclScope.READ);
            case UPLOAD_DRAFTS_FOR_READ_ONLY_DOCUMENTS -> checkAcl(projectRef, userRef, aggregatedRole, teamRefs,
                isItemOwner, ProjectAclType.UPLOAD_DOCUMENT_DRAFTS, ProjectRole.ADMIN, AclScope.WRITE);
            case EDIT_DOCUMENT_STATUS -> checkWriteAcl(projectRef, userRef, aggregatedRole, teamRefs, isItemOwner,
                ProjectAclType.EDIT_DOCUMENT_STATUS, ProjectRole.ADMIN);
            case ADD_ISSUE_BOARD -> checkWriteAcl(projectRef, userRef, aggregatedRole, teamRefs, isItemOwner,
                ProjectAclType.ADD_ISSUE_BOARD, ProjectRole.MEMBER);
            case LEAVE_PROJECT -> aggregatedRole != ProjectRole.OWNER;
        };
    }

    private boolean checkWriteAcl(String projectRef, String userRef, ProjectRole aggregatedRole,
        List<String> teamRefs, boolean isItemOwner, ProjectAclType aclType, ProjectRole defaultRequired) {
        return checkAcl(projectRef, userRef, aggregatedRole, teamRefs, isItemOwner,
            aclType, defaultRequired, AclScope.WRITE);
    }

    private boolean checkAcl(String projectRef, String userRef, ProjectRole aggregatedRole,
        List<String> teamRefs, boolean isItemOwner, ProjectAclType aclType,
        ProjectRole defaultRequired, AclScope requiredScope) {
        if (aggregatedRole.hasAdminRights() && defaultRequired != ProjectRole.OWNER) {
            return true;
        }
        Optional<Integer> aclId = projectAclDao.findAclId(projectRef, aclType);
        if (aclId.isEmpty()) {
            return ProjectRole.isAllowed(aggregatedRole, defaultRequired);
        }
        Optional<AclScope> grantedScope = aclDao.getScopeNonAdmin(
            projectRef, projectRef, aclType.toAclType(), aclId.get(), userRef, teamRefs, isItemOwner);
        return grantedScope.map(s -> AclScope.hasAccess(requiredScope, s)).orElse(false);
    }

    private boolean isOwnerOfOwningOrganization(String projectRef, String requestingUserRef) {
        Optional<Integer> orgUserId = projectOwnerDao.findOrganizationOwnerUserId(projectRef);
        if (orgUserId.isEmpty()) {
            return false;
        }
        return projectOwnerDao.isOrgMemberWithRole(orgUserId.get(), requestingUserRef, "OWNER");
    }
}
