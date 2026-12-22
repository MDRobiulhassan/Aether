package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.internal.RotatedRefreshTokenDTO;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.UserStatus;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.security.JwtTokenProvider;
import com.aether.controlplane.identity.component.RefreshTokenManager;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.service.SessionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SessionServiceImpl implements SessionService {

    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenManager refreshTokenManager;
    private final UserRepository userRepository;

    @Override
    @Transactional(noRollbackFor = AuthException.class)
    public AuthTokensDTO refresh(String rawRefreshToken) {
        validateRefreshToken(rawRefreshToken);
        RotatedRefreshTokenDTO rotatedToken = refreshTokenManager.rotate(rawRefreshToken);
        User user = findActiveUser(rotatedToken.userId());
        return new AuthTokensDTO(
            jwtTokenProvider.generateAccessToken(user.getId()),
            rotatedToken.rawToken()
        );
    }

    @Override
    public void endSession(String rawRefreshToken) {
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            refreshTokenManager.revokeFamilyOf(rawRefreshToken);
        }
    }

    private void validateRefreshToken(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw AuthException.tokenInvalid();
        }
    }

    private User findActiveUser(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(AuthException::tokenInvalid);
        if (user.getStatus() != UserStatus.ACTIVE) {
            refreshTokenManager.revokeAllForUser(user.getId());
            throw AuthException.accountSuspended();
        }
        return user;
    }
}
