package com.aether.controlplane.audit.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum AuditAction {

    ORGANIZATION_CREATED("organization.created", "organization"),
    INVITATION_ACCEPTED("invitation.accepted", "invitation"),
    ORGANIZATION_UPDATED("organization.updated", "organization"),
    ORGANIZATION_DELETED("organization.deleted", "organization"),
    MEMBER_ROLE_CHANGED("member.role_changed", "member"),
    MEMBER_REMOVED("member.removed", "member"),
    MEMBER_LEFT("member.left", "member"),
    INVITATION_SENT("invitation.sent", "invitation"),
    INVITATION_REVOKED("invitation.revoked", "invitation"),

    PROJECT_CREATED("project.created", "project"),
    PROJECT_UPDATED("project.updated", "project"),
    PROJECT_DELETED("project.deleted", "project"),
    PROJECT_ARCHIVED("project.archived", "project"),
    PROJECT_UNARCHIVED("project.unarchived", "project"),
    ENVIRONMENT_CREATED("environment.created", "environment"),
    ENVIRONMENT_DELETED("environment.deleted", "environment"),

    API_KEY_CREATED("api_key.created", "api_key"),
    API_KEY_REVOKED("api_key.revoked", "api_key"),

    ENVIRONMENT_VARIABLE_SET("environment_variable.set", "environment_variable"),
    ENVIRONMENT_VARIABLE_DELETED("environment_variable.deleted", "environment_variable");

    private final String code;
    private final String resourceType;
}
