package com.aether.controlplane.project.component;

import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.common.tenant.TenantContext;
import com.aether.controlplane.project.entity.Project;
import com.aether.controlplane.project.repository.ProjectRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProjectFinder {

    private final ProjectRepository projectRepository;

    /** Finds a project that belongs to the current organization, or throws 404. */
    public Project require(UUID projectId) {
        return projectRepository
                .findByIdAndOrganizationId(projectId, TenantContext.requireTenantId())
                .orElseThrow(() -> new ResourceNotFoundException("Project"));
    }
}
