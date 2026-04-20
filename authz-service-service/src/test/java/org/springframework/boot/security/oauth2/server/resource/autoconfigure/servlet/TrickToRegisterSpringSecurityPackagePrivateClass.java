package org.springframework.boot.security.oauth2.server.resource.autoconfigure.servlet;

import org.springframework.context.annotation.Import;

/**
 * Class required to use test-slicing for web layer with applied security configuration related to OAuth2 resource server with JWT.
 * As it is package-private, it needs to be registered manually.
 */
@Import(OAuth2ResourceServerJwtConfiguration.class)
public class TrickToRegisterSpringSecurityPackagePrivateClass {

}
