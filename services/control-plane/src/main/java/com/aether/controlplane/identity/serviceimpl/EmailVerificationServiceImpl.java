package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.identity.component.OneTimeCodeManager;
import com.aether.controlplane.identity.dto.request.emailverify.VerifyEmailRequest;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.OtpPurpose;
import com.aether.controlplane.identity.enums.UserStatus;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.service.EmailVerificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private final UserRepository userRepository;
    private final OneTimeCodeManager oneTimeCodes;

    @Override
    @Transactional(noRollbackFor = AuthException.class)
    public void verify(VerifyEmailRequest request) {
        User user = userRepository.findByEmail(User.normalizeEmail(request.email())).orElseThrow(AuthException::oneTimeTokenInvalid);

        oneTimeCodes.consume(user.getId(), OtpPurpose.EMAIL_VERIFICATION, request.code());

        if (!user.isEmailVerified()) {
            user.setEmailVerifiedAt(Instant.now());
        }
    }

    @Override
    @Transactional
    public void resend(String email) {
        userRepository.findByEmail(User.normalizeEmail(email))
            .filter(user -> !user.isEmailVerified() && user.getStatus() == UserStatus.ACTIVE)
            .ifPresent(user -> oneTimeCodes.issue(user, OtpPurpose.EMAIL_VERIFICATION));
    }
}
