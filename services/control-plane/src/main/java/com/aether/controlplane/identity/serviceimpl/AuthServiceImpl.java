package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.identity.credential.OneTimeCodeManager;
import com.aether.controlplane.identity.credential.PasswordHasher;
import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.request.auth.LoginRequest;
import com.aether.controlplane.identity.dto.request.auth.SignupRequest;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.OtpPurpose;
import com.aether.controlplane.identity.enums.UserStatus;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.mail.AccountExistsMailSender;
import com.aether.controlplane.identity.mapper.entity.UserEntityMapper;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.service.AuthService;
import com.aether.controlplane.identity.token.AuthTokenIssuer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final AuthTokenIssuer authTokenIssuer;
    private final OneTimeCodeManager oneTimeCodeManager;
    private final AccountExistsMailSender accountExistsMailSender;

    @Override
    @Transactional
    public void signup(SignupRequest request) {
        String email = User.normalizeEmail(request.email());
        userRepository.findByEmail(email).ifPresentOrElse(
            this::handleExistingAccount,
            () -> register(request.name().trim(), email));
    }

    @Override
    public AuthTokensDTO login(LoginRequest request) {
        User user = authenticate(request);
        validateAccount(user);
        return authTokenIssuer.issueFor(user.getId());
    }

    private void register(String name, String email) {
        User user = userRepository.saveAndFlush(UserEntityMapper.toNewLocalUser(name, email));
        oneTimeCodeManager.issue(user, OtpPurpose.EMAIL_VERIFICATION);
    }

    private void handleExistingAccount(User user) {
        if (user.getStatus() != UserStatus.ACTIVE) {
            return;
        }
        if (user.isEmailVerified()) {
            accountExistsMailSender.send(user.getEmail());
            return;
        }
        oneTimeCodeManager.issue(user, OtpPurpose.EMAIL_VERIFICATION);
    }

    private User authenticate(LoginRequest request) {
        User user = userRepository
            .findByEmail(User.normalizeEmail(request.email()))
            .orElse(null);

        boolean passwordMatches = passwordHasher.matches(
            request.password(),
            user != null ? user.getPasswordHash() : null
        );

        if (user == null || !passwordMatches) {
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
