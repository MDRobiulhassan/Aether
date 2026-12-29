package com.aether.controlplane.project.controller;

import com.aether.controlplane.common.dto.PageResponse;
import com.aether.controlplane.common.security.AuthenticatedUser;
import com.aether.controlplane.project.dto.request.CreateProjectRequest;
import com.aether.controlplane.project.dto.request.UpdateProjectRequest;
import com.aether.controlplane.project.dto.response.ProjectResponse;
import com.aether.controlplane.project.service.ProjectService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @PostMapping
    public ResponseEntity<?> createProject(@Valid @RequestBody CreateProjectRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectService.createProject(request));
    }

    @GetMapping
    public ResponseEntity<?> listProjects(
        @RequestParam(name = "page", defaultValue = "0") @Min(0) int pageNumber,
        @RequestParam(name = "size", defaultValue = "20") @Min(1) @Max(100) int pageSize) {
        return ResponseEntity.ok(projectService.listProjects(pageNumber, pageSize));
    }

    @GetMapping("/{projectId}")
    public ResponseEntity<?> getProject(@PathVariable UUID projectId) {
        return ResponseEntity.ok(projectService.getProject(projectId));
    }

    @PutMapping("/{projectId}")
    public ResponseEntity<?> updateProject(@PathVariable UUID projectId,
                                           @Valid @RequestBody UpdateProjectRequest request) {
        return ResponseEntity.ok(projectService.updateProject(projectId, request));
    }

    @DeleteMapping("/{projectId}")
    public ResponseEntity<?> deleteProject(@AuthenticationPrincipal AuthenticatedUser user,
                                           @PathVariable UUID projectId) {
        projectService.deleteProject(user.id(), projectId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{projectId}/archive")
    public ResponseEntity<?> archiveProject(@PathVariable UUID projectId) {
        return ResponseEntity.ok(projectService.archiveProject(projectId));
    }

    @PostMapping("/{projectId}/unarchive")
    public ResponseEntity<?> unarchiveProject(@PathVariable UUID projectId) {
        return ResponseEntity.ok(projectService.unarchiveProject(projectId));
    }
}
