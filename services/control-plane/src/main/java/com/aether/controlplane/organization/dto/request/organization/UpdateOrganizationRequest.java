package com.aether.controlplane.organization.dto.request.organization;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateOrganizationRequest(
    @NotBlank @Size(max = 120) String name,
    @Size(max = 2000) String description
) {
}
