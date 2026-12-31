package com.aether.controlplane.common.crypto;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "aether.encryption")
public record EncryptionProperties(@NotBlank String masterKey) {
}
