package com.aether.controlplane.identity.service;

import com.aether.controlplane.identity.dto.internal.IssuedRefreshTokenDTO;
import com.aether.controlplane.identity.dto.internal.RotatedRefreshTokenDTO;

import java.util.UUID;

public interface RefreshTokenService {

    IssuedRefreshTokenDTO issue(UUID userId, UUID familyId);

    RotatedRefreshTokenDTO rotate(String rawToken);

    void revokeFamilyOf(String rawToken);

    void revokeAllForUser(UUID userId);
}
