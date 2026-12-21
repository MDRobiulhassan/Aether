package com.aether.controlplane.identity.component;

import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.internal.IssuedRefreshTokenDTO;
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
        IssuedRefreshTokenDTO refresh = refreshTokenManager.issue(userId, null);
        return new AuthTokensDTO(jwtTokenProvider.generateAccessToken(userId), refresh.rawToken());
    }
}
