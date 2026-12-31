package com.aether.controlplane.project.controller;

import com.aether.controlplane.project.dto.request.environmentvariable.SetEnvironmentVariableRequest;
import com.aether.controlplane.project.service.EnvironmentVariableService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/projects/{projectId}/environments/{environmentId}/variables")
@RequiredArgsConstructor
public class EnvironmentVariableController {

    private static final String NAME_PATTERN = "^[A-Z_][A-Z0-9_]*$";

    private final EnvironmentVariableService environmentVariableService;

    @PutMapping("/{name}")
    public ResponseEntity<?> setVariable(
        @PathVariable UUID projectId,
        @PathVariable UUID environmentId,
        @PathVariable @Size(max = 100) @Pattern(regexp = NAME_PATTERN) String name,
        @Valid @RequestBody SetEnvironmentVariableRequest request) {
        return ResponseEntity.ok(environmentVariableService.setVariable(projectId, environmentId, name, request));
    }

    @GetMapping
    public ResponseEntity<?> listVariables(
        @PathVariable UUID projectId, @PathVariable UUID environmentId) {
        return ResponseEntity.ok(environmentVariableService.listVariables(projectId, environmentId));
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<?> deleteVariable(@PathVariable UUID projectId,
                                            @PathVariable UUID environmentId,
                                            @PathVariable String name) {
        environmentVariableService.deleteVariable(projectId, environmentId, name);
        return ResponseEntity.noContent().build();
    }
}
