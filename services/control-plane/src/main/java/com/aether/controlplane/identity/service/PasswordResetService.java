package com.aether.controlplane.identity.service;

import com.aether.controlplane.identity.dto.request.ResetPasswordRequest;

public interface PasswordResetService {

    void requestResetPassword(String email);

    void resetPassword(ResetPasswordRequest request);
}
