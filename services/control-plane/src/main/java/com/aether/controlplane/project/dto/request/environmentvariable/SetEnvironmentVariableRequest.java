package com.aether.controlplane.project.dto.request.environmentvariable;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SetEnvironmentVariableRequest(
    @NotNull @Size(max = 10_000) String value,
    boolean secret
) {
}
