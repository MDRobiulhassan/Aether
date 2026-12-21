package com.aether.controlplane.identity.component;

import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class AuthTokenIssuer {

    private final RefreshTokenManager refreshTokenManager;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthTokensDTO issueFor(UUID userId) {
        String refreshToken = refreshTokenManager.issue(userId);
        return new AuthTokensDTO(jwtTokenProvider.generateAccessToken(userId), refreshToken);
    }
}
