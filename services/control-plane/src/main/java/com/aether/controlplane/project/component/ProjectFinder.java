package com.aether.controlplane.project.component;

import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.common.tenant.TenantContext;
import com.aether.controlplane.project.entity.Project;
import com.aether.controlplane.project.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class ProjectFinder {

    private final ProjectRepository projectRepository;
    private final ProjectAccessPolicy projectAccessPolicy;

    public Project getById(UUID projectId) {
        projectAccessPolicy.requireAccessTo(projectId);
        return projectRepository
            .findByIdAndOrganizationId(projectId, TenantContext.requireTenantId())
            .orElseThrow(() -> new ResourceNotFoundException("Project"));
    }
}
