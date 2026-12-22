package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.identity.component.AccountExistsMailSender;
import com.aether.controlplane.identity.component.AuthTokenIssuer;
import com.aether.controlplane.identity.component.OneTimeCodeManager;
import com.aether.controlplane.identity.component.PasswordHasher;
import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.request.auth.LoginRequest;
import com.aether.controlplane.identity.dto.request.auth.SignupRequest;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.OtpPurpose;
import com.aether.controlplane.identity.enums.UserStatus;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.mapper.entity.UserEntityMapper;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final AuthTokenIssuer tokenIssuer;
    private final OneTimeCodeManager oneTimeCodes;
    private final AccountExistsMailSender accountExistsMailSender;

    @Override
    @Transactional
    public void signup(SignupRequest request) {
        String passwordHash = passwordHasher.hashConfirmed(request.password(), request.confirmPassword());
        String email = User.normalizeEmail(request.email());

        Optional<User> existingUser = userRepository.findByEmail(email);
        if (existingUser.isPresent()) {
            handleExistingAccount(existingUser.get(), passwordHash);
            return;
        }
        User savedUser = userRepository.saveAndFlush(
            UserEntityMapper.toNewLocalUser(request.name().trim(), email, passwordHash));
        oneTimeCodes.issue(savedUser, OtpPurpose.EMAIL_VERIFICATION);
    }

    @Override
    public AuthTokensDTO login(LoginRequest request) {
        User user = authenticate(request);
        validateAccount(user);
        return tokenIssuer.issueFor(user.getId());
    }

    private void handleExistingAccount(User user, String passwordHash) {
        if (user.getStatus() != UserStatus.ACTIVE) {
            return;
        }
        if (user.isEmailVerified()) {
            accountExistsMailSender.send(user.getEmail());
            return;
        }
        user.setPasswordHash(passwordHash);
        oneTimeCodes.issue(user, OtpPurpose.EMAIL_VERIFICATION);
    }

    private User authenticate(LoginRequest request) {
        User user = userRepository
            .findByEmail(User.normalizeEmail(request.email()))
            .orElse(null);

        boolean passwordOk = passwordHasher.matches(
            request.password(),
            user != null ? user.getPasswordHash() : null
        );

        if (user == null || !passwordOk) {
            throw AuthException.invalidCredentials();
        }

        return user;
    }

    private void validateAccount(User user) {
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw AuthException.accountSuspended();
        }

        if (!user.isEmailVerified()) {
            throw AuthException.emailNotVerified();
        }
    }
}
