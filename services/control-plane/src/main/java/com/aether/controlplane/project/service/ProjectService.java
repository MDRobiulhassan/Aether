package com.aether.controlplane.project.service;

import com.aether.controlplane.common.dto.PageResponse;
import com.aether.controlplane.project.dto.request.project.CreateProjectRequest;
import com.aether.controlplane.project.dto.request.project.UpdateProjectRequest;
import com.aether.controlplane.project.dto.response.ProjectResponse;

import java.util.UUID;

public interface ProjectService {

    ProjectResponse createProject(CreateProjectRequest request);

    PageResponse<ProjectResponse> listProjects(int pageNumber, int pageSize);

    ProjectResponse getProject(UUID projectId);

    ProjectResponse updateProject(UUID projectId, UpdateProjectRequest request);

    void deleteProject(UUID actorUserId, UUID projectId);

    ProjectResponse archiveProject(UUID projectId);

    ProjectResponse unarchiveProject(UUID projectId);
}
