package com.aether.controlplane.project.serviceimpl;

import com.aether.controlplane.audit.enums.AuditAction;
import com.aether.controlplane.audit.event.AuditEvent;
import com.aether.controlplane.common.exception.ConflictException;
import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.project.component.ProjectFinder;
import com.aether.controlplane.project.dto.request.environment.CreateEnvironmentRequest;
import com.aether.controlplane.project.dto.response.environment.EnvironmentResponse;
import com.aether.controlplane.project.entity.Project;
import com.aether.controlplane.project.entity.ProjectEnvironment;
import com.aether.controlplane.project.mapper.dto.EnvironmentDtoMapper;
import com.aether.controlplane.project.mapper.entity.EnvironmentEntityMapper;
import com.aether.controlplane.project.repository.ProjectEnvironmentRepository;
import com.aether.controlplane.project.service.EnvironmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnvironmentServiceImpl implements EnvironmentService {

    private final ProjectEnvironmentRepository environmentRepository;
    private final ProjectFinder projectFinder;
    private final EnvironmentDtoMapper environmentDtoMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:manage')")
    @Transactional
    public EnvironmentResponse createEnvironment(UUID projectId, CreateEnvironmentRequest request) {
        Project project = projectFinder.getById(projectId);
        project.ensureModifiable();
        ProjectEnvironment environment =
            saveNewEnvironment(EnvironmentEntityMapper.toEntity(project, request.name()));
        publishAuditEvent(AuditAction.ENVIRONMENT_CREATED, environment);
        return environmentDtoMapper.toResponse(environment);
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.canReadProjects()")
    @Transactional(readOnly = true)
    public List<EnvironmentResponse> listEnvironments(UUID projectId) {
        Project project = projectFinder.getById(projectId);
        return environmentRepository.findByProjectIdOrderByNameAsc(project.getId())
            .stream()
            .map(environmentDtoMapper::toResponse)
            .toList();
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:manage')")
    @Transactional
    public void deleteEnvironment(UUID projectId, UUID environmentId) {
        Project project = projectFinder.getById(projectId);
        project.ensureModifiable();
        ProjectEnvironment environment = environmentRepository
            .findByIdAndProjectId(environmentId, project.getId())
            .orElseThrow(() -> new ResourceNotFoundException("Environment"));
        environmentRepository.delete(environment);
        publishAuditEvent(AuditAction.ENVIRONMENT_DELETED, environment);
    }

    private ProjectEnvironment saveNewEnvironment(ProjectEnvironment environment) {
        try {
            return environmentRepository.saveAndFlush(environment);
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("This project already has an environment with that name.");
        }
    }

    private void publishAuditEvent(AuditAction action, ProjectEnvironment environment) {
        eventPublisher.publishEvent(new AuditEvent(action, environment.getId(),
            Map.of("name", environment.getName(), "projectId", environment.getProject().getId())));
    }
}
