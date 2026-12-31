package com.aether.controlplane.project.serviceimpl;

import com.aether.controlplane.audit.enums.AuditAction;
import com.aether.controlplane.audit.event.AuditEvent;
import com.aether.controlplane.common.dto.PageResponse;
import com.aether.controlplane.common.exception.ConflictException;
import com.aether.controlplane.common.tenant.TenantContext;
import com.aether.controlplane.organization.entity.Organization;
import com.aether.controlplane.organization.repository.OrganizationRepository;
import com.aether.controlplane.project.component.ProjectAccessPolicy;
import com.aether.controlplane.project.component.ProjectFinder;
import com.aether.controlplane.project.dto.request.project.CreateProjectRequest;
import com.aether.controlplane.project.dto.request.project.UpdateProjectRequest;
import com.aether.controlplane.project.dto.response.project.ProjectResponse;
import com.aether.controlplane.project.entity.Project;
import com.aether.controlplane.project.mapper.dto.ProjectDtoMapper;
import com.aether.controlplane.project.mapper.entity.ProjectEntityMapper;
import com.aether.controlplane.project.repository.ProjectRepository;
import com.aether.controlplane.project.service.ProjectService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final OrganizationRepository organizationRepository;
    private final ProjectFinder projectFinder;
    private final ProjectAccessPolicy projectAccessPolicy;
    private final ProjectDtoMapper projectDtoMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:manage')")
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {
        projectAccessPolicy.requireOrganizationWideAccess();
        Organization organization = organizationRepository.getReferenceById(TenantContext.requireTenantId());
        Project project = saveNewProject(ProjectEntityMapper.toEntity(organization, request));
        publishAuditEvent(AuditAction.PROJECT_CREATED, project);
        return projectDtoMapper.toResponse(project);
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.canReadProjects()")
    @Transactional(readOnly = true)
    public PageResponse<ProjectResponse> listProjects(int pageNumber, int pageSize) {
        projectAccessPolicy.requireOrganizationWideAccess();
        return PageResponse.from(projectRepository
            .findByOrganizationIdOrderByNameAscIdAsc(
                TenantContext.requireTenantId(), PageRequest.of(pageNumber, pageSize))
            .map(projectDtoMapper::toResponse));
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.canReadProjects()")
    @Transactional(readOnly = true)
    public ProjectResponse getProject(UUID projectId) {
        return projectDtoMapper.toResponse(projectFinder.getById(projectId));
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:manage')")
    @Transactional
    public ProjectResponse updateProject(UUID projectId, UpdateProjectRequest request) {
        Project project = projectFinder.getById(projectId);
        project.ensureModifiable();
        project.setName(request.name().trim());
        project.setDescription(request.description());
        publishAuditEvent(AuditAction.PROJECT_UPDATED, project);
        return projectDtoMapper.toResponse(project);
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:manage')")
    @Transactional
    public void deleteProject(UUID projectId) {
        Project project = projectFinder.getById(projectId);
        project.softDelete(TenantContext.current().userId());
        publishAuditEvent(AuditAction.PROJECT_DELETED, project);
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:manage')")
    @Transactional
    public ProjectResponse archiveProject(UUID projectId) {
        Project project = projectFinder.getById(projectId);
        if (project.archive()) {
            publishAuditEvent(AuditAction.PROJECT_ARCHIVED, project);
        }
        return projectDtoMapper.toResponse(project);
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:manage')")
    @Transactional
    public ProjectResponse unarchiveProject(UUID projectId) {
        Project project = projectFinder.getById(projectId);
        if (project.unarchive()) {
            publishAuditEvent(AuditAction.PROJECT_UNARCHIVED, project);
        }
        return projectDtoMapper.toResponse(project);
    }

    private Project saveNewProject(Project project) {
        try {
            return projectRepository.saveAndFlush(project);
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("This slug is already used by another project.");
        }
    }

    private void publishAuditEvent(AuditAction action, Project project) {
        eventPublisher.publishEvent(new AuditEvent(action, project.getId(), Map.of("name", project.getName())));
    }
}
