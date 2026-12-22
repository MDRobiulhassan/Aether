package com.aether.controlplane.identity.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "aether.security.otp")
public record OtpProperties(
    @NotBlank @Size(min = 32, message = "OTP pepper must be at least 32 characters") String pepper,
    @NotNull Duration ttl,
    @Min(1) int maxAttempts,
    @NotNull Duration resendCooldown,
    @NotNull Duration resetTicketTtl
) {
}
