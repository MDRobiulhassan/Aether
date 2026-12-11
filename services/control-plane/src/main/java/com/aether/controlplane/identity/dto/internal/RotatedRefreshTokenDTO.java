package com.aether.controlplane.identity.dto.internal;

import java.util.UUID;

public record RotatedRefreshTokenDTO(
    UUID userId,
    String rawToken
) {
}
