package com.aether.controlplane.identity.dto.request.avatar;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record AvatarUploadRequest(
    @NotBlank @Pattern(regexp = "^image/(jpeg|png|webp)$", message = "must be JPEG, PNG or WebP") String contentType,
    @Positive @Max(2_097_152) long size
) {
}
