package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.identity.component.AuthTokenIssuer;
import com.aether.controlplane.identity.component.OneTimeCodeManager;
import com.aether.controlplane.identity.component.PasswordHasher;
import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.request.LoginRequest;
import com.aether.controlplane.identity.dto.request.SignupRequest;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.OtpPurpose;
import com.aether.controlplane.identity.enums.UserStatus;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.mapper.entity.UserMapper;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final AuthTokenIssuer tokenIssuer;
    private final OneTimeCodeManager oneTimeCodes;

    @Override
    @Transactional
    public void signup(SignupRequest request) {
        User user = UserMapper.toNewLocalUser(
            request.name().trim(),
            request.email(),
            passwordHasher.hashConfirmed(request.password(), request.confirmPassword()));
        User saved;
        try {
            saved = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw AuthException.emailAlreadyRegistered();
        }
        oneTimeCodes.issue(saved, OtpPurpose.EMAIL_VERIFICATION);
    }

    @Override
    public AuthTokensDTO login(LoginRequest request) {
        User user = userRepository.findByEmail(User.normalizeEmail(request.email())).orElse(null);

        boolean passwordOk = passwordHasher.matches(request.password(), user != null ? user.getPasswordHash() : null);

        if (user == null || !passwordOk) {
            throw AuthException.invalidCredentials();
        }
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw AuthException.accountSuspended();
        }
        if (!user.isEmailVerified()) {
            throw AuthException.emailNotVerified();
        }
        return tokenIssuer.issueFor(user.getId());
    }
}
