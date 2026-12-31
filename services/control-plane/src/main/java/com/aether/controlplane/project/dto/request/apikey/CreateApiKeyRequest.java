package com.aether.controlplane.project.dto.request.apikey;

import com.aether.controlplane.project.enums.ApiKeyScope;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record CreateApiKeyRequest(
    @NotBlank @Size(max = 100) String name,
    UUID projectId,
    @NotEmpty Set<@NotNull ApiKeyScope> scopes,
    @Future Instant expiresAt
) {
}
