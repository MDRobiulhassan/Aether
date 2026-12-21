package com.aether.controlplane.identity.service;

import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.request.LoginRequest;
import com.aether.controlplane.identity.dto.request.SignupRequest;

public interface AuthService {

    void signup(SignupRequest request);

    AuthTokensDTO login(LoginRequest request);
}
