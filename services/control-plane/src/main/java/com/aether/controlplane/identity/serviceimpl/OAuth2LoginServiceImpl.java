package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.internal.OAuthProfileDTO;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.entity.UserIdentity;
import com.aether.controlplane.identity.enums.UserStatus;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.mapper.entity.UserEntityMapper;
import com.aether.controlplane.identity.mapper.entity.UserIdentityMapper;
import com.aether.controlplane.identity.mapper.provider.OAuthProfileMapper;
import com.aether.controlplane.identity.repository.UserIdentityRepository;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.service.OAuth2LoginService;
import com.aether.controlplane.identity.token.AuthTokenIssuer;
import com.aether.controlplane.identity.token.RefreshTokenManager;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OAuth2LoginServiceImpl implements OAuth2LoginService {

    private final UserRepository userRepository;
    private final UserIdentityRepository userIdentityRepository;
    private final OAuthProfileMapper oAuthProfileMapper;
    private final RefreshTokenManager refreshTokenManager;
    private final AuthTokenIssuer authTokenIssuer;

    @Override
    @Transactional
    public AuthTokensDTO login(String registrationId, OAuth2User oauthUser) {
        OAuthProfileDTO profile = oAuthProfileMapper.toOAuthProfile(registrationId, oauthUser);
        validateProfile(profile);
        User user = resolveUser(profile);
        validateUserStatus(user);
        return authTokenIssuer.issueFor(user.getId());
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
        return findIdentity(profile)
            .map(identity -> updateExistingIdentity(identity, now))
            .orElseGet(() -> resolveNewIdentity(profile, now));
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
        return userIdentityRepository.findByProviderAndProviderSubject(profile.provider(), profile.subject());
    }

    private void validateVerifiedEmail(OAuthProfileDTO profile) {
        if (profile.email() == null || profile.email().isBlank() || !profile.emailVerified()) {
            throw AuthException.emailNotVerified();
        }
    }

    private User createUser(OAuthProfileDTO profile, String email, Instant now) {
        return userRepository.save(UserEntityMapper.toNewOAuthUser(profile, email, now));
    }

    private void createIdentity(User user, OAuthProfileDTO profile, Instant now) {
        userIdentityRepository.save(UserIdentityMapper.toEntity(user, profile, now));
    }

    private User updateExistingIdentity(UserIdentity identity, Instant now) {
        identity.setLastLoginAt(now);
        return userRepository.findById(identity.getUser().getId())
            .orElseThrow(AuthException::unauthenticated);
    }

    private User resolveNewIdentity(OAuthProfileDTO profile, Instant now) {
        validateVerifiedEmail(profile);
        String email = User.normalizeEmail(profile.email());

        User user = userRepository.findByEmail(email)
            .map(existingUser -> claimIfUnverified(existingUser, now))
            .orElseGet(() -> createUser(profile, email, now));
        createIdentity(user, profile, now);
        return user;
    }
}
