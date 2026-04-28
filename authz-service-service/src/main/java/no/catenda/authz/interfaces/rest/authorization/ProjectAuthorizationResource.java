package no.catenda.authz.interfaces.rest.authorization;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import no.catenda.authz.domain.authorization.AclAuthorizeResult;
import no.catenda.authz.domain.authorization.AclScope;
import no.catenda.authz.domain.authorization.AuthorizationService;
import no.catenda.authz.domain.authorization.AuthorizeResult;
import no.catenda.authz.domain.authorization.MemberRecord;
import no.catenda.authz.interfaces.rest.authorization.dto.AclAuthorizeRequest;
import no.catenda.authz.interfaces.rest.authorization.dto.AclAuthorizeResponse;
import no.catenda.authz.interfaces.rest.authorization.dto.AuthorizeDeniedResponse;
import no.catenda.authz.interfaces.rest.authorization.dto.AuthorizeRequest;
import no.catenda.authz.interfaces.rest.authorization.dto.AuthorizeResponse;
import no.catenda.authz.interfaces.rest.authorization.dto.MemberInfoDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/v1/projects/{projectRef}")
public class ProjectAuthorizationResource {

    private final AuthorizationService authorizationService;

    @PostMapping("/authorize")
    ResponseEntity<?> authorize(
        @PathVariable String projectRef,
        @RequestBody AuthorizeRequest request) {
        try {
            AuthorizeResult result = authorizationService.authorize(
                projectRef, request.userId(), request.clientRef(), request.permissions());
            return switch (result) {
                case AuthorizeResult.Denied d -> ResponseEntity.status(403)
                    .body(new AuthorizeDeniedResponse(d.reason() != null ? d.reason().name() : null));
                case AuthorizeResult.Granted g -> ResponseEntity.ok(
                    new AuthorizeResponse(toDto(g.member()), g.teamRefs(), g.grants()));
            };
        } catch (Exception e) {
            log.error("Authorization failed for project {}, user {}", projectRef, request.userId(), e);
            return ResponseEntity.status(403).body(new AuthorizeDeniedResponse("INTERNAL_ERROR"));
        }
    }

    @PostMapping("/acl-authorize")
    ResponseEntity<?> aclAuthorize(
        @PathVariable String projectRef,
        @RequestBody AclAuthorizeRequest request) {
        try {
            AclScope requiredScope = AclScope.valueOf(request.requiredScope());
            AclAuthorizeResult result = authorizationService.aclAuthorize(
                projectRef, request.userId(), request.clientRef(),
                request.aclCollection() != null ? request.aclCollection().collectionRef() : null,
                request.aclCollection() != null ? request.aclCollection().aclType() : null,
                request.aclId(), requiredScope, request.isItemOwner());
            return switch (result) {
                case AclAuthorizeResult.Denied d -> ResponseEntity.status(403)
                    .body(new AuthorizeDeniedResponse(d.reason() != null ? d.reason().name() : null));
                case AclAuthorizeResult.Granted g -> ResponseEntity.ok(new AclAuthorizeResponse(true));
            };
        } catch (Exception e) {
            log.error("ACL authorization failed for project {}, user {}", projectRef, request.userId(), e);
            return ResponseEntity.status(403).body(new AuthorizeDeniedResponse("INTERNAL_ERROR"));
        }
    }

    private static MemberInfoDto toDto(MemberRecord member) {
        return new MemberInfoDto(member.role(), member.aggregatedRole(),
            member.memberDeleted(), member.clientRef());
    }
}
