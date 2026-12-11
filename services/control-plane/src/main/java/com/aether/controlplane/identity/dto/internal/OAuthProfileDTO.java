package com.aether.controlplane.identity.dto.internal;

import com.aether.controlplane.identity.enums.AuthProvider;

public record OAuthProfileDTO(
    AuthProvider provider,
    String subject,
    String email,
    boolean emailVerified,
    String name,
    String avatarUrl
) {
}
