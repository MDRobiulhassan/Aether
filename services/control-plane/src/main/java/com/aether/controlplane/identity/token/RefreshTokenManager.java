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
        refreshTokenRepository.findByTokenHash(TokenHasher.sha256Hex(rawToken)).ifPresent(refreshToken -> {
            refreshTokenRepository.revokeFamily(refreshToken.getFamilyId(), now);
            refreshToken.getUser().setTokensValidAfter(now);
        });
    }

    @Transactional
    public void revokeAllForUser(UUID userId) {
        Instant now = Instant.now();
        refreshTokenRepository.revokeAllByUser(userId, now);
        userRepository.findById(userId).ifPresent(user -> user.setTokensValidAfter(now));
    }

    private boolean wasRotated(RefreshToken refreshToken) {
        return refreshToken.getReplacedBy() != null;
    }

    private boolean wasJustRotated(RefreshToken refreshToken, Instant now) {
        return refreshToken.getRevokedAt().isAfter(now.minus(jwtProperties.refreshReuseGrace()));
    }

    private RefreshToken buildToken(User user, UUID familyId, String rawToken) {
        return RefreshTokenMapper.toEntity(
            user, familyId, TokenHasher.sha256Hex(rawToken), Instant.now().plus(jwtProperties.refreshTtl()));
    }

    private void handleTokenReuse(RefreshToken refreshToken, Instant now) {
        int revokedCount = refreshTokenRepository.revokeFamily(refreshToken.getFamilyId(), now);
        refreshToken.getUser().setTokensValidAfter(now);
        log.warn("Refresh token reuse detected for user {}, family {} revoked ({} tokens)",
            refreshToken.getUser().getId(), refreshToken.getFamilyId(), revokedCount);
    }

    private RotatedRefreshTokenDTO createReplacementToken(RefreshToken currentToken, Instant now) {
        String rawToken = TokenHasher.newOpaqueToken();
        RefreshToken replacementToken = buildToken(currentToken.getUser(), currentToken.getFamilyId(), rawToken);
        RefreshToken savedReplacementToken = refreshTokenRepository.save(replacementToken);
        currentToken.setRevokedAt(now);
        currentToken.setLastUsedAt(now);
        currentToken.setReplacedBy(savedReplacementToken);
        return new RotatedRefreshTokenDTO(currentToken.getUser().getId(), rawToken);
    }
}
