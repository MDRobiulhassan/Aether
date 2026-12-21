package com.aether.controlplane.identity.service;

import com.aether.controlplane.identity.dto.request.ResetPasswordRequest;

public interface PasswordResetService {

    void requestReset(String email);

    void reset(ResetPasswordRequest request);
}
