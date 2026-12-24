package com.aether.controlplane.identity.dto.response;

import java.util.UUID;

public record UserResponse(
    UUID id,
    String name,
    String email,
    String avatarUrl,
    boolean emailVerified,
    boolean hasPassword
) {
}
