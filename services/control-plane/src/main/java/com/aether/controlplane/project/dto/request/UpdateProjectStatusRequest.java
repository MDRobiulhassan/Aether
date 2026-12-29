package com.aether.controlplane.project.dto.request;

import com.aether.controlplane.project.enums.ProjectStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateProjectStatusRequest(@NotNull ProjectStatus status) {
}
