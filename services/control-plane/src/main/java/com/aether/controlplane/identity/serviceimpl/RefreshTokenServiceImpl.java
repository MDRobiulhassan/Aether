package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.identity.component.RefreshTokenManager;
import com.aether.controlplane.identity.dto.internal.IssuedRefreshTokenDTO;
import com.aether.controlplane.identity.dto.internal.RotatedRefreshTokenDTO;
import com.aether.controlplane.identity.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImpl implements RefreshTokenService {

    private final RefreshTokenManager refreshTokenManager;

    @Override
    public IssuedRefreshTokenDTO issue(UUID userId, UUID familyId) {
        return refreshTokenManager.issue(userId, familyId);
    }

    @Override
    public RotatedRefreshTokenDTO rotate(String rawToken) {
        return refreshTokenManager.rotate(rawToken);
    }

    @Override
    public void revokeFamilyOf(String rawToken) {
        refreshTokenManager.revokeFamilyOf(rawToken);
    }

    @Override
    public void revokeAllForUser(UUID userId) {
        refreshTokenManager.revokeAllForUser(userId);
    }
}
