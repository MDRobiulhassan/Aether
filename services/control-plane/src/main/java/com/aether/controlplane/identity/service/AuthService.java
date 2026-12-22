package com.aether.controlplane.identity.service;

import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.request.auth.LoginRequest;
import com.aether.controlplane.identity.dto.request.auth.SignupRequest;

public interface AuthService {

    void signup(SignupRequest request);

    AuthTokensDTO login(LoginRequest request);
}
