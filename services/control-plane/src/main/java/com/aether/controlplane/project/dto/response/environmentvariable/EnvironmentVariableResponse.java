package com.aether.controlplane.project.dto.response.environmentvariable;

import java.time.Instant;

public record EnvironmentVariableResponse(String name, String value, boolean secret, Instant updatedAt) {
}
