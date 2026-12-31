package com.aether.controlplane.project.component;

import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.project.entity.Project;
import com.aether.controlplane.project.entity.ProjectEnvironment;
import com.aether.controlplane.project.repository.ProjectEnvironmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class EnvironmentFinder {

    private final ProjectFinder projectFinder;
    private final ProjectEnvironmentRepository environmentRepository;

    public ProjectEnvironment getById(UUID projectId, UUID environmentId) {
        Project project = projectFinder.getById(projectId);
        return environmentRepository.findByIdAndProjectId(environmentId, project.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Environment"));
    }

    public ProjectEnvironment getModifiableById(UUID projectId, UUID environmentId) {
        ProjectEnvironment environment = getById(projectId, environmentId);
        environment.getProject().ensureModifiable();
        return environment;
    }
}
