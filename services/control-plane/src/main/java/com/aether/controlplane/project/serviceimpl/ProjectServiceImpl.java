package com.aether.controlplane.project.serviceimpl;

import com.aether.controlplane.audit.enums.AuditAction;
import com.aether.controlplane.audit.event.AuditEvent;
import com.aether.controlplane.common.dto.PageResponse;
import com.aether.controlplane.common.exception.ConflictException;
import com.aether.controlplane.common.tenant.TenantContext;
import com.aether.controlplane.organization.entity.Organization;
import com.aether.controlplane.organization.repository.OrganizationRepository;
import com.aether.controlplane.project.component.ProjectFinder;
import com.aether.controlplane.project.dto.request.CreateProjectRequest;
import com.aether.controlplane.project.dto.request.UpdateProjectRequest;
import com.aether.controlplane.project.dto.request.UpdateProjectStatusRequest;
import com.aether.controlplane.project.dto.response.ProjectResponse;
import com.aether.controlplane.project.entity.Project;
import com.aether.controlplane.project.enums.ProjectStatus;
import com.aether.controlplane.project.mapper.dto.ProjectDtoMapper;
import com.aether.controlplane.project.mapper.entity.ProjectEntityMapper;
import com.aether.controlplane.project.repository.ProjectRepository;
import com.aether.controlplane.project.service.ProjectService;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final OrganizationRepository organizationRepository;
    private final ProjectDtoMapper projectDtoMapper;
    private final ProjectFinder projectFinder;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:create')")
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        Organization organization =
                organizationRepository.getReferenceById(TenantContext.requireTenantId());
        Project project = ProjectEntityMapper.toEntity(organization, request);
        try {
            project = projectRepository.saveAndFlush(project);
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("This project slug is already taken.");
        }
        eventPublisher.publishEvent(new AuditEvent(AuditAction.PROJECT_CREATED, project.getId(),
                Map.of("name", project.getName(), "slug", project.getSlug())));
        return projectDtoMapper.toResponse(project);
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:read')")
    @Transactional(readOnly = true)
    public PageResponse<ProjectResponse> listProjects(int pageNumber, int pageSize, ProjectStatus status) {
        UUID organizationId = TenantContext.requireTenantId();
        PageRequest pageable = PageRequest.of(pageNumber, pageSize);
        Page<Project> page = status == null
                ? projectRepository.findByOrganizationIdOrderByCreatedAtDescIdDesc(organizationId, pageable)
                : projectRepository.findByOrganizationIdAndStatusOrderByCreatedAtDescIdDesc(
                        organizationId, status, pageable);
        return PageResponse.from(page.map(projectDtoMapper::toResponse));
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:read')")
    @Transactional(readOnly = true)
    public ProjectResponse getProject(UUID projectId) {
        return projectDtoMapper.toResponse(projectFinder.require(projectId));
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:update')")
    @Transactional
    public ProjectResponse updateProject(UUID projectId, UpdateProjectRequest request) {
        Project project = projectFinder.require(projectId);
        project.setName(request.name().trim());
        project.setDescription(request.description());
        projectRepository.flush(); // so updatedAt is current in the response
        eventPublisher.publishEvent(new AuditEvent(AuditAction.PROJECT_UPDATED, project.getId(),
                Map.of("name", project.getName())));
        return projectDtoMapper.toResponse(project);
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:update')")
    @Transactional
    public ProjectResponse changeProjectStatus(UUID projectId, UpdateProjectStatusRequest request) {
        Project project = projectFinder.require(projectId);
        ProjectStatus previous = project.getStatus();
        if (previous != request.status()) {
            project.setStatus(request.status());
            projectRepository.flush();
            eventPublisher.publishEvent(new AuditEvent(AuditAction.PROJECT_STATUS_CHANGED, project.getId(),
                    Map.of("previousStatus", previous.name(), "newStatus", request.status().name())));
        }
        return projectDtoMapper.toResponse(project);
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:delete')")
    @Transactional
    public void deleteProject(UUID userId, UUID projectId) {
        Project project = projectFinder.require(projectId);
        project.softDelete(userId);
        eventPublisher.publishEvent(new AuditEvent(AuditAction.PROJECT_DELETED, project.getId(),
                Map.of("name", project.getName(), "slug", project.getSlug())));
    }
}
