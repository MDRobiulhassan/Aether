package com.aether.controlplane.identity.component;

import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.identity.dto.internal.IssuedRefreshTokenDTO;
import com.aether.controlplane.identity.dto.internal.RotatedRefreshTokenDTO;
import com.aether.controlplane.identity.entity.RefreshToken;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.mapper.entity.RefreshTokenMapper;
import com.aether.controlplane.identity.repository.RefreshTokenRepository;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.security.JwtProperties;
import com.aether.controlplane.identity.security.TokenHasher;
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
    public IssuedRefreshTokenDTO issue(UUID userId, UUID familyId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User"));

        String rawToken = TokenHasher.newOpaqueToken();
        RefreshToken token = buildToken(user, familyId != null ? familyId : UUID.randomUUID(), rawToken);
        RefreshToken savedToken = refreshTokenRepository.save(token);
        return new IssuedRefreshTokenDTO(rawToken, savedToken);
    }

    @Transactional(noRollbackFor = AuthException.class)
    public RotatedRefreshTokenDTO rotate(String rawToken) {
        Instant now = Instant.now();

        RefreshToken current = refreshTokenRepository.findByTokenHashForUpdate(TokenHasher.sha256Hex(rawToken))
            .orElseThrow(AuthException::tokenInvalid);

        if (current.getRevokedAt() != null) {
            if (wasJustRotated(current, now)) {
                throw AuthException.tokenInvalid();
            }
            handleTokenReuse(current, now);
            throw AuthException.refreshTokenReused();
        }

        if (!current.getExpiresAt().isAfter(now)) {
            throw AuthException.tokenInvalid();
        }

        return createReplacementToken(current, now);
    }

    @Transactional
    public void revokeFamilyOf(String rawToken) {
        refreshTokenRepository.findByTokenHash(TokenHasher.sha256Hex(rawToken))
            .ifPresent(token -> refreshTokenRepository.revokeFamily(token.getFamilyId(), Instant.now()));
    }

    @Transactional
    public void revokeAllForUser(UUID userId) {
        refreshTokenRepository.revokeAllByUser(userId, Instant.now());
    }

    private boolean wasJustRotated(RefreshToken token, Instant now) {
        return token.getReplacedBy() != null
            && token.getRevokedAt().isAfter(now.minus(jwtProperties.refreshReuseGrace()));
    }

    private RefreshToken buildToken(User user, UUID familyId, String rawToken) {
        return RefreshTokenMapper.toEntity(
            user, familyId, TokenHasher.sha256Hex(rawToken), Instant.now().plus(jwtProperties.refreshTtl()));
    }

    private void handleTokenReuse(RefreshToken token, Instant now) {
        int revoked = refreshTokenRepository.revokeFamily(token.getFamilyId(), now);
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
