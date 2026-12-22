package com.aether.controlplane.identity.service;

import com.aether.controlplane.identity.dto.request.passwordreset.ResetPasswordRequest;
import com.aether.controlplane.identity.dto.request.passwordreset.VerifyOtpRequest;
import com.aether.controlplane.identity.dto.response.ResetTicketResponse;

public interface PasswordResetService {
    void requestResetPassword(String email);

    ResetTicketResponse verifyOtp(VerifyOtpRequest request);

    void resetPassword(ResetPasswordRequest request);
}
