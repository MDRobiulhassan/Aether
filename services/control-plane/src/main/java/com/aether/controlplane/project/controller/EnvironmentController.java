package com.aether.controlplane.project.controller;

import com.aether.controlplane.project.dto.request.CreateEnvironmentRequest;
import com.aether.controlplane.project.dto.response.EnvironmentResponse;
import com.aether.controlplane.project.service.EnvironmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/environments")
@RequiredArgsConstructor
public class EnvironmentController {

    private final EnvironmentService environmentService;

    @PostMapping
    public ResponseEntity<?> createEnvironment(
        @PathVariable UUID projectId, @Valid @RequestBody CreateEnvironmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(environmentService.createEnvironment(projectId, request));
    }

    @GetMapping
    public ResponseEntity<?> listEnvironments(@PathVariable UUID projectId) {
        return ResponseEntity.ok(environmentService.listEnvironments(projectId));
    }

    @DeleteMapping("/{environmentId}")
    public ResponseEntity<?> deleteEnvironment(@PathVariable UUID projectId,
                                               @PathVariable UUID environmentId) {
        environmentService.deleteEnvironment(projectId, environmentId);
        return ResponseEntity.noContent().build();
    }
}
