package com.aether.controlplane.organization.dto.request.invite;

import com.aether.controlplane.organization.enums.OrganizationRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record InviteMemberRequest(
    @NotBlank @Email @Size(max = 254) String email,
    @NotNull OrganizationRole role
) {
}
