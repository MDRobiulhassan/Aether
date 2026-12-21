package com.aether.controlplane.identity.service;

import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;

public interface SessionService {

    AuthTokensDTO refresh(String rawRefreshToken);

    void endSession(String rawRefreshToken);
}
