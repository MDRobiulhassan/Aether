package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.identity.component.OneTimeCodeManager;
import com.aether.controlplane.identity.component.PasswordHasher;
import com.aether.controlplane.identity.component.PasswordResetTicketManager;
import com.aether.controlplane.identity.component.RefreshTokenManager;
import com.aether.controlplane.identity.dto.request.passwordreset.ResetPasswordRequest;
import com.aether.controlplane.identity.dto.request.passwordreset.VerifyOtpRequest;
import com.aether.controlplane.identity.dto.response.ResetTicketResponse;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.OtpPurpose;
import com.aether.controlplane.identity.enums.UserStatus;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.service.PasswordResetService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final OneTimeCodeManager oneTimeCodes;
    private final PasswordResetTicketManager resetTickets;
    private final RefreshTokenManager refreshTokenManager;

    @Override
    @Transactional
    public void requestResetPassword(String email) {
        findActiveByEmail(email)
            .ifPresent(user -> oneTimeCodes.issue(user, OtpPurpose.PASSWORD_RESET));
    }

    @Override
    @Transactional(noRollbackFor = AuthException.class)
    public ResetTicketResponse verifyOtp(VerifyOtpRequest request) {
        User user = findActiveByEmail(request.email())
            .orElseThrow(AuthException::oneTimeTokenInvalid);
        oneTimeCodes.consume(user.getId(), OtpPurpose.PASSWORD_RESET, request.code());
        return resetTickets.issue(user.getId());
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String passwordHash = passwordHasher.hashConfirmed(request.newPassword(), request.confirmPassword());
        UUID userId = resetTickets.consume(request.resetToken());

        User user = userRepository.findById(userId)
            .filter(found -> found.getStatus() == UserStatus.ACTIVE)
            .orElseThrow(AuthException::oneTimeTokenInvalid);

        user.setPasswordHash(passwordHash);
        if (!user.isEmailVerified()) {
            user.setEmailVerifiedAt(Instant.now());
        }
        refreshTokenManager.revokeAllForUser(userId);
    }

    private Optional<User> findActiveByEmail(String email) {
        return userRepository.findByEmail(User.normalizeEmail(email))
            .filter(user -> user.getStatus() == UserStatus.ACTIVE);
    }
}
