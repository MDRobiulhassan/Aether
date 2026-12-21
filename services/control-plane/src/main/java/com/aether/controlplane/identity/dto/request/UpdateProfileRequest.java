package com.aether.controlplane.identity.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @NotBlank @Size(max = 120) String name,
    @Size(max = 2048) @Pattern(regexp = "^https://\\S+$", message = "must be an https URL") String avatarUrl
) {
}
