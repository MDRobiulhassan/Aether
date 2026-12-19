package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.identity.component.RefreshTokenManager;
import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.internal.IssuedRefreshTokenDTO;
import com.aether.controlplane.identity.dto.internal.OAuthProfileDTO;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.entity.UserIdentity;
import com.aether.controlplane.identity.enums.UserStatus;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.mapper.entity.UserIdentityMapper;
import com.aether.controlplane.identity.mapper.entity.UserMapper;
import com.aether.controlplane.identity.mapper.provider.OAuthProfileMapper;
import com.aether.controlplane.identity.repository.UserIdentityRepository;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.security.JwtTokenProvider;
import com.aether.controlplane.identity.service.OAuth2LoginService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OAuth2LoginServiceImpl implements OAuth2LoginService {

    private final UserRepository userRepository;
    private final UserIdentityRepository identityRepository;
    private final OAuthProfileMapper oauthProfileMapper;
    private final RefreshTokenManager refreshTokenManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional
    public AuthTokensDTO login(String registrationId, OAuth2User oauthUser) {
        OAuthProfileDTO profile = oauthProfileMapper.from(registrationId, oauthUser);
        validateProfile(profile);

        User user = resolveUser(profile);
        validateUserStatus(user);

        IssuedRefreshTokenDTO refresh = refreshTokenManager.issue(user.getId(), null);
        return new AuthTokensDTO(jwtTokenProvider.generateAccessToken(user.getId()), refresh.rawToken());
    }

    private void validateProfile(OAuthProfileDTO profile) {
        if (profile.subject() == null || profile.subject().isBlank()) {
            throw AuthException.unauthenticated();
        }
    }

    private void validateUserStatus(User user) {
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw AuthException.accountSuspended();
        }
    }

    private User resolveUser(OAuthProfileDTO profile) {
        Instant now = Instant.now();

        Optional<UserIdentity> identity = findIdentity(profile);
        if (identity.isPresent()) {
            UserIdentity existingIdentity = identity.get();
            existingIdentity.setLastLoginAt(now);
            return userRepository.findById(existingIdentity.getUser().getId())
                .orElseThrow(AuthException::unauthenticated);
        }

        validateVerifiedEmail(profile);
        String email = normalizeEmail(profile.email());
        User user = findUserByEmail(email)
            .map(existing -> claimIfUnverified(existing, now)).orElseGet(() -> createUser(profile, email, now));
        createIdentity(user, profile, now);
        return user;
    }

    private User claimIfUnverified(User user, Instant now) {
        if (!user.isEmailVerified()) {
            user.setEmailVerifiedAt(now);
            user.setPasswordHash(null);
            refreshTokenManager.revokeAllForUser(user.getId());
        }
        return user;
    }

    private Optional<UserIdentity> findIdentity(OAuthProfileDTO profile) {
        return identityRepository.findByProviderAndProviderSubject(profile.provider(), profile.subject());
    }

    private void validateVerifiedEmail(OAuthProfileDTO profile) {
        if (profile.email() == null || profile.email().isBlank() || !profile.emailVerified()) {
            throw AuthException.emailNotVerified();
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private Optional<User> findUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    private User createUser(OAuthProfileDTO profile, String email, Instant now) {
        User user = UserMapper.toNewOAuthUser(profile, email, now);
        return userRepository.save(user);
    }

    private void createIdentity(User user, OAuthProfileDTO profile, Instant now) {
        UserIdentity identity = UserIdentityMapper.toEntity(user, profile, now);
        identityRepository.save(identity);
    }
}
