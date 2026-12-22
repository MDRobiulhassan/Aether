package com.aether.controlplane.identity.service;

import com.aether.controlplane.identity.dto.request.emailverify.VerifyEmailRequest;

public interface EmailVerificationService {

    void verify(VerifyEmailRequest request);

    void resend(String email);
}
