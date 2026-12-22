package com.aether.controlplane.identity.dto.request.passwordreset;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
    @NotBlank @Size(max = 100) String resetToken,
    @NotBlank @Size(min = 8, max = 72) String newPassword,
    @NotBlank @Size(max = 72) String confirmPassword
) {
}
