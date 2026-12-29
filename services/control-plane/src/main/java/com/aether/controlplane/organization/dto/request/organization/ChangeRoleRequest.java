package com.aether.controlplane.organization.dto.request.organization;

import com.aether.controlplane.organization.enums.OrganizationRole;
import jakarta.validation.constraints.NotNull;

public record ChangeRoleRequest(@NotNull OrganizationRole role) {
}
