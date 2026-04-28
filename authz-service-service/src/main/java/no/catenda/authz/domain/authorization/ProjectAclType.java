package no.catenda.authz.domain.authorization;

public enum ProjectAclType {
    ADD_ISSUE_BOARD, INVITE_USER, EDIT_DOCUMENT_STATUS, UPLOAD_DOCUMENT_DRAFTS, ADD_MODEL, DOWNLOAD_MODELS, UPLOAD_MODELS;

    public String toDbValue() {
        return switch (this) {
            case ADD_ISSUE_BOARD -> "ADD_ISSUE_BOARD";
            case INVITE_USER -> "INVITE_NEW_MEMBER";
            case EDIT_DOCUMENT_STATUS -> "EDIT_DOCUMENT_STATUS";
            case UPLOAD_DOCUMENT_DRAFTS -> "UPLOAD_DRAFTS";
            case ADD_MODEL -> "CREATE_MODEL";
            case DOWNLOAD_MODELS -> "DOWNLOAD_MODELS";
            case UPLOAD_MODELS -> "UPLOAD_MODELS";
        };
    }

    public AclType toAclType() {
        return switch (this) {
            case ADD_ISSUE_BOARD -> AclType.ADD_ISSUE_BOARD;
            case INVITE_USER -> AclType.INVITE_NEW_MEMBER;
            case EDIT_DOCUMENT_STATUS -> AclType.EDIT_DOCUMENT_STATUS;
            case UPLOAD_DOCUMENT_DRAFTS -> AclType.UPLOAD_DOCUMENT_DRAFTS;
            case ADD_MODEL -> AclType.ADD_MODEL;
            case DOWNLOAD_MODELS -> AclType.DOWNLOAD_MODELS;
            case UPLOAD_MODELS -> AclType.UPLOAD_MODELS;
        };
    }
}
