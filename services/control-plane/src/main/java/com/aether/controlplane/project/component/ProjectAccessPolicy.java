package com.aether.controlplane.project.component;

import com.aether.controlplane.common.exception.ApiException;
import com.aether.controlplane.common.exception.ErrorCode;
import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.common.security.AuthenticatedApiKey;
import com.aether.controlplane.common.security.CurrentActorProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProjectAccessPolicy {

    private final CurrentActorProvider currentActorProvider;

    public void requireAccessTo(UUID projectId) {
        if (currentActorProvider.requireActor() instanceof AuthenticatedApiKey apiKey
            && apiKey.isRestrictedToProject()
            && !apiKey.projectId().equals(projectId)) {
            throw new ResourceNotFoundException("Project");
        }
    }

    public void requireOrganizationWideAccess() {
        if (currentActorProvider.requireActor() instanceof AuthenticatedApiKey apiKey
            && apiKey.isRestrictedToProject()) {
            throw new ApiException(ErrorCode.ACCESS_DENIED, "This API key is limited to one project.");
        }
    }
}
