package com.aether.controlplane.common.security;

import java.util.Set;
import java.util.UUID;

public record AuthenticatedApiKey(
    UUID id,
    UUID organizationId,
    UUID projectId,
    Set<String> scopes
) implements ActorPrincipal {

    public static final String ROLE = "API_KEY";

    public boolean hasScope(String scope) {
        return scopes.contains(scope);
    }

    public boolean isRestrictedToProject() {
        return projectId != null;
    }
}
