package com.aether.controlplane.identity.dto.internal;

import com.aether.controlplane.identity.entity.RefreshToken;

public record IssuedRefreshTokenDTO(
    String rawToken,
    RefreshToken entity
) {
}
