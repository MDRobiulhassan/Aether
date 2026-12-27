package com.aether.controlplane.identity.credential;

import com.aether.controlplane.common.security.TokenHasher;
import com.aether.controlplane.identity.config.OtpProperties;
import com.aether.controlplane.identity.dto.response.ResetTicketResponse;
import com.aether.controlplane.identity.exception.AuthException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class PasswordResetTicketManager {

    private static final String TICKET_PREFIX = "pwreset:";
    private static final String OWNER_PREFIX = "pwreset:user:";

    private final StringRedisTemplate redisTemplate;
    private final OtpProperties otpProperties;

    public ResetTicketResponse issue(UUID userId) {
        invalidate(userId);
        String rawToken = TokenHasher.newOpaqueToken();
        String tokenHash = TokenHasher.sha256Hex(rawToken);
        Duration timeToLive = otpProperties.resetTicketTtl();
        redisTemplate.opsForValue().set(TICKET_PREFIX + tokenHash, userId.toString(), timeToLive);
        redisTemplate.opsForValue().set(OWNER_PREFIX + userId, tokenHash, timeToLive);
        return new ResetTicketResponse(rawToken, timeToLive.toSeconds());
    }

    public UUID consume(String rawToken) {
        String userId = redisTemplate.opsForValue()
            .getAndDelete(TICKET_PREFIX + TokenHasher.sha256Hex(rawToken));
        if (userId == null) {
            throw AuthException.oneTimeTokenInvalid();
        }
        redisTemplate.delete(OWNER_PREFIX + userId);
        return UUID.fromString(userId);
    }

    public void invalidate(UUID userId) {
        String tokenHash = redisTemplate.opsForValue().getAndDelete(OWNER_PREFIX + userId);
        if (tokenHash != null) {
            redisTemplate.delete(TICKET_PREFIX + tokenHash);
        }
    }
}
