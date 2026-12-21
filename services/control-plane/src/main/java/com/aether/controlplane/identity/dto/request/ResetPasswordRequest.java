package com.aether.controlplane.identity.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
    @NotBlank @Email @Size(max = 254) String email,
    @NotBlank @Pattern(regexp = "^\\d{6}$", message = "must be a 6-digit code") String code,
    @NotBlank @Size(min = 8, max = 72) String newPassword,
    @NotBlank @Size(max = 72) String confirmPassword
) {
}
