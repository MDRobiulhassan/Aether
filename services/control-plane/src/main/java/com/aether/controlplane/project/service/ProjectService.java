package com.aether.controlplane.project.service;

import com.aether.controlplane.common.dto.PageResponse;
import com.aether.controlplane.project.dto.request.CreateProjectRequest;
import com.aether.controlplane.project.dto.request.UpdateProjectRequest;
import com.aether.controlplane.project.dto.request.UpdateProjectStatusRequest;
import com.aether.controlplane.project.dto.response.ProjectResponse;
import com.aether.controlplane.project.enums.ProjectStatus;
import java.util.UUID;

public interface ProjectService {

    ProjectResponse createProject(CreateProjectRequest request);

    PageResponse<ProjectResponse> listProjects(int pageNumber, int pageSize, ProjectStatus status);

    ProjectResponse getProject(UUID projectId);

    ProjectResponse updateProject(UUID projectId, UpdateProjectRequest request);

    ProjectResponse changeProjectStatus(UUID projectId, UpdateProjectStatusRequest request);

    void deleteProject(UUID userId, UUID projectId);
}
