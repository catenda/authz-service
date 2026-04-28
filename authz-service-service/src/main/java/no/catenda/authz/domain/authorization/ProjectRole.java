package no.catenda.authz.domain.authorization;

public enum ProjectRole {
    OWNER, ADMIN, MEMBER;

    public boolean hasAdminRights() {
        return this == OWNER || this == ADMIN;
    }

    public static boolean isAllowed(ProjectRole role, ProjectRole required) {
        return switch (role) {
            case OWNER -> true;
            case ADMIN -> required != OWNER;
            case MEMBER -> required == MEMBER;
        };
    }
}
