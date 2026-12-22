package com.aether.controlplane.identity.dto.request.avatar;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AvatarConfirmRequest(
    @NotBlank @Pattern(regexp = "^avatars/[0-9a-f-]{36}/[0-9a-f-]{36}$", message = "invalid key") String key
) {
}
