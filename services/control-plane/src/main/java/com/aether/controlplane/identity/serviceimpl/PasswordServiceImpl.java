package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.common.exception.ApiException;
import com.aether.controlplane.common.exception.ErrorCode;
import com.aether.controlplane.identity.credential.OneTimeCodeManager;
import com.aether.controlplane.identity.credential.PasswordHasher;
import com.aether.controlplane.identity.credential.PasswordResetTicketManager;
import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.request.passwordchange.ChangePasswordRequest;
import com.aether.controlplane.identity.dto.request.passwordreset.ResetPasswordRequest;
import com.aether.controlplane.identity.dto.request.passwordreset.VerifyOtpRequest;
import com.aether.controlplane.identity.dto.response.ResetTicketResponse;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.OtpPurpose;
import com.aether.controlplane.identity.enums.UserStatus;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.service.PasswordService;
import com.aether.controlplane.identity.token.AuthTokenIssuer;
import com.aether.controlplane.identity.token.RefreshTokenManager;
import com.aether.controlplane.identity.user.UserFinder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PasswordServiceImpl implements PasswordService {

    private final UserRepository userRepository;
    private final UserFinder userFinder;
    private final PasswordHasher passwordHasher;
    private final OneTimeCodeManager oneTimeCodeManager;
    private final PasswordResetTicketManager passwordResetTicketManager;
    private final RefreshTokenManager refreshTokenManager;
    private final AuthTokenIssuer authTokenIssuer;

    @Override
    @Transactional
    public void requestReset(String email) {
        findActiveByEmail(email)
            .ifPresent(user -> oneTimeCodeManager.issue(user, OtpPurpose.PASSWORD_RESET));
    }

    @Override
    @Transactional(noRollbackFor = AuthException.class)
    public ResetTicketResponse verifyOtp(VerifyOtpRequest request) {
        User user = findActiveByEmail(request.email())
            .orElseThrow(AuthException::oneTimeTokenInvalid);
        oneTimeCodeManager.consume(user.getId(), OtpPurpose.PASSWORD_RESET, request.code());
        return passwordResetTicketManager.issue(user.getId());
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String passwordHash = passwordHasher.hashConfirmed(request.newPassword(), request.confirmPassword());
        UUID userId = passwordResetTicketManager.consume(request.resetToken());

        User user = userRepository.findById(userId)
            .filter(foundUser -> foundUser.getStatus() == UserStatus.ACTIVE)
            .orElseThrow(AuthException::oneTimeTokenInvalid);

        user.setPasswordHash(passwordHash);
        if (!user.isEmailVerified()) {
            user.setEmailVerifiedAt(Instant.now());
        }
        refreshTokenManager.revokeAllForUser(userId);
    }

    @Override
    @Transactional
    public AuthTokensDTO changePassword(UUID userId, ChangePasswordRequest request) {
        User user = userFinder.getById(userId);
        validateCurrentPassword(request.currentPassword(), user);
        user.setPasswordHash(passwordHasher.hashConfirmed(request.newPassword(), request.confirmPassword()));
        passwordResetTicketManager.invalidate(userId);
        refreshTokenManager.revokeAllForUser(userId);
        return authTokenIssuer.issueFor(userId);
    }

    private Optional<User> findActiveByEmail(String email) {
        return userRepository.findByEmail(User.normalizeEmail(email))
            .filter(user -> user.getStatus() == UserStatus.ACTIVE);
    }

    private void validateCurrentPassword(String currentPassword, User user) {
        if (user.getPasswordHash() == null) {
            throw invalidCurrentPasswordException("No password is set. Use \"Forgot password\" to create one.");
        }
        if (!passwordHasher.matches(currentPassword, user.getPasswordHash())) {
            throw invalidCurrentPasswordException("Current password is incorrect.");
        }
    }

    private ApiException invalidCurrentPasswordException(String detail) {
        return new ApiException(ErrorCode.VALIDATION_FAILED, detail).withExtension("field", "currentPassword");
    }
}
