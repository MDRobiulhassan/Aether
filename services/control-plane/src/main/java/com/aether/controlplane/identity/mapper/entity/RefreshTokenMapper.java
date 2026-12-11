package com.aether.controlplane.identity.mapper.entity;

import com.aether.controlplane.identity.entity.RefreshToken;
import com.aether.controlplane.identity.entity.User;
import lombok.experimental.UtilityClass;

import java.time.Instant;
import java.util.UUID;

@UtilityClass
public class RefreshTokenMapper {

    public static RefreshToken toEntity(User user, UUID familyId, String tokenHash, Instant expiresAt) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setFamilyId(familyId);
        refreshToken.setTokenHash(tokenHash);
        refreshToken.setExpiresAt(expiresAt);
        return refreshToken;
    }
}
