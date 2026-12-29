package com.aether.controlplane.project.controller;

import com.aether.controlplane.common.dto.PageResponse;
import com.aether.controlplane.common.security.AuthenticatedUser;
import com.aether.controlplane.project.dto.request.CreateProjectRequest;
import com.aether.controlplane.project.dto.request.UpdateProjectRequest;
import com.aether.controlplane.project.dto.request.UpdateProjectStatusRequest;
import com.aether.controlplane.project.dto.response.ProjectResponse;
import com.aether.controlplane.project.enums.ProjectStatus;
import com.aether.controlplane.project.service.ProjectService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProjectResponse createProject(@Valid @RequestBody CreateProjectRequest request) {
        return projectService.createProject(request);
    }

    @GetMapping
    public PageResponse<ProjectResponse> listProjects(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size,
            @RequestParam(required = false) ProjectStatus status) {
        return projectService.listProjects(page, size, status);
    }

    @GetMapping("/{projectId}")
    public ProjectResponse getProject(@PathVariable UUID projectId) {
        return projectService.getProject(projectId);
    }

    @PutMapping("/{projectId}")
    public ProjectResponse updateProject(@PathVariable UUID projectId,
                                         @Valid @RequestBody UpdateProjectRequest request) {
        return projectService.updateProject(projectId, request);
    }

    @PatchMapping("/{projectId}/status")
    public ProjectResponse changeProjectStatus(@PathVariable UUID projectId,
                                               @Valid @RequestBody UpdateProjectStatusRequest request) {
        return projectService.changeProjectStatus(projectId, request);
    }

    @DeleteMapping("/{projectId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProject(@AuthenticationPrincipal AuthenticatedUser user,
                              @PathVariable UUID projectId) {
        projectService.deleteProject(user.id(), projectId);
    }
}
