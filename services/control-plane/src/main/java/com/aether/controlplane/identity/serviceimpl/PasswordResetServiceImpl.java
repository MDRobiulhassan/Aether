package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.identity.dto.request.ResetPasswordRequest;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.OtpPurpose;
import com.aether.controlplane.identity.enums.UserStatus;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.component.PasswordHasher;
import com.aether.controlplane.identity.component.OneTimeCodeManager;
import com.aether.controlplane.identity.component.RefreshTokenManager;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.service.PasswordResetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final OneTimeCodeManager oneTimeCodes;
    private final RefreshTokenManager refreshTokenManager;

    @Override
    @Transactional
    public void requestResetPassword(String email) {
        userRepository.findByEmail(User.normalizeEmail(email))
            .filter(user -> user.getStatus() == UserStatus.ACTIVE)
            .ifPresent(user -> oneTimeCodes.issue(user, OtpPurpose.PASSWORD_RESET));
    }

    @Override
    @Transactional(noRollbackFor = AuthException.class)
    public void resetPassword(ResetPasswordRequest request) {
        User user = findActiveUser(request.email());

        oneTimeCodes.consume(
            user.getId(),
            OtpPurpose.PASSWORD_RESET,
            request.code()
        );

        updatePassword(user, request);
        refreshTokenManager.revokeAllForUser(user.getId());
    }

    private User findActiveUser(String email) {
        return userRepository.findByEmail(User.normalizeEmail(email))
            .filter(user -> user.getStatus() == UserStatus.ACTIVE)
            .orElseThrow(AuthException::oneTimeTokenInvalid);
    }

    private void updatePassword(User user, ResetPasswordRequest request) {
        user.setPasswordHash(passwordHasher.hashConfirmed(
            request.newPassword(),
            request.confirmPassword()
        ));

        if (!user.isEmailVerified()) {
            user.setEmailVerifiedAt(Instant.now());
        }
    }
}
