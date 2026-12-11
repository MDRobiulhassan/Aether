package com.aether.controlplane.identity.service;

import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;

import java.util.UUID;


public interface SessionService {
    AuthTokensDTO startSession(UUID userId);

    AuthTokensDTO refresh(String rawRefreshToken);

    void endSession(String rawRefreshToken);
}
