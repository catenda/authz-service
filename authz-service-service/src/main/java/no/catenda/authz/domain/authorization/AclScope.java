package no.catenda.authz.domain.authorization;

public enum AclScope {
    READ(1), WRITE(2), EDIT_ACL(3);

    private final int value;

    AclScope(int value) {
        this.value = value;
    }

    public int getValue() {
        return value;
    }

    public static boolean hasAccess(AclScope required, AclScope granted) {
        if (granted == null) {
            return false;
        }
        return granted.value >= required.value;
    }

    public static AclScope max(AclScope a, AclScope b) {
        if (a == null) {
            return b;
        }
        if (b == null) {
            return a;
        }
        return a.value >= b.value ? a : b;
    }

    public static AclScope fromFlags(boolean read, boolean write, boolean editAcl) {
        if (editAcl) {
            return EDIT_ACL;
        }
        if (write) {
            return WRITE;
        }
        if (read) {
            return READ;
        }
        return null;
    }
}
