package com.aether.controlplane.identity.service;

import com.aether.controlplane.identity.dto.request.emailverify.VerifyEmailRequest;
import com.aether.controlplane.identity.dto.response.ResetTicketResponse;

public interface EmailVerificationService {
    ResetTicketResponse verifyEmail(VerifyEmailRequest request);

    void resendVerificationEmail(String email);
}
