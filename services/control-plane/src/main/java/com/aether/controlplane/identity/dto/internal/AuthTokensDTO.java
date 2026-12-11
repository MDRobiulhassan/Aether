package com.aether.controlplane.identity.dto.internal;

public record AuthTokensDTO(
    String accessToken,
    String refreshToken
) {
}
