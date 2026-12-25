package com.aether.controlplane.identity.token;

import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.common.security.TokenHasher;
import com.aether.controlplane.identity.config.JwtProperties;
import com.aether.controlplane.identity.dto.internal.RotatedRefreshTokenDTO;
import com.aether.controlplane.identity.entity.RefreshToken;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.mapper.entity.RefreshTokenMapper;
import com.aether.controlplane.identity.repository.RefreshTokenRepository;
import com.aether.controlplane.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class RefreshTokenManager {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final JwtProperties jwtProperties;

    @Transactional
    public String issue(UUID userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User"));
        String rawToken = TokenHasher.newOpaqueToken();
        refreshTokenRepository.save(buildToken(user, UUID.randomUUID(), rawToken));
        return rawToken;
    }

    @Transactional(noRollbackFor = AuthException.class)
    public RotatedRefreshTokenDTO rotate(String rawToken) {
        Instant now = Instant.now();

        RefreshToken currentToken = refreshTokenRepository.findByTokenHashForUpdate(TokenHasher.sha256Hex(rawToken))
            .orElseThrow(AuthException::tokenInvalid);

        if (currentToken.getRevokedAt() != null) {
            if (!wasRotated(currentToken) || wasJustRotated(currentToken, now)) {
                throw AuthException.tokenInvalid();
            }
            handleTokenReuse(currentToken, now);
            throw AuthException.refreshTokenReused();
        }

        if (!currentToken.getExpiresAt().isAfter(now)) {
            throw AuthException.tokenInvalid();
        }

        return createReplacementToken(currentToken, now);
    }

    @Transactional
    public void revokeFamilyOf(String rawToken) {
        Instant now = Instant.now();
        refreshTokenRepository.findByTokenHash(TokenHasher.sha256Hex(rawToken)).ifPresent(token -> {
            refreshTokenRepository.revokeFamily(token.getFamilyId(), now);
            token.getUser().setTokensValidAfter(now);
        });
    }

    @Transactional
    public void revokeAllForUser(UUID userId) {
        Instant now = Instant.now();
        refreshTokenRepository.revokeAllByUser(userId, now);
        userRepository.findById(userId).ifPresent(user -> user.setTokensValidAfter(now));
    }

    private boolean wasRotated(RefreshToken token) {
        return token.getReplacedBy() != null;
    }

    private boolean wasJustRotated(RefreshToken token, Instant now) {
        return token.getRevokedAt().isAfter(now.minus(jwtProperties.refreshReuseGrace()));
    }

    private RefreshToken buildToken(User user, UUID familyId, String rawToken) {
        return RefreshTokenMapper.toEntity(
            user, familyId, TokenHasher.sha256Hex(rawToken), Instant.now().plus(jwtProperties.refreshTtl()));
    }

    private void handleTokenReuse(RefreshToken token, Instant now) {
        int revoked = refreshTokenRepository.revokeFamily(token.getFamilyId(), now);
        token.getUser().setTokensValidAfter(now);
        log.warn("Refresh token reuse detected for user {}, family {} revoked ({} tokens)",
            token.getUser().getId(), token.getFamilyId(), revoked);
    }

    private RotatedRefreshTokenDTO createReplacementToken(RefreshToken current, Instant now) {
        String rawToken = TokenHasher.newOpaqueToken();
        RefreshToken replacement = buildToken(current.getUser(), current.getFamilyId(), rawToken);
        RefreshToken savedReplacement = refreshTokenRepository.save(replacement);
        current.setRevokedAt(now);
        current.setLastUsedAt(now);
        current.setReplacedBy(savedReplacement);
        return new RotatedRefreshTokenDTO(current.getUser().getId(), rawToken);
    }
}
