package com.aether.controlplane.identity.credential;

import com.aether.controlplane.identity.config.OtpProperties;
import com.aether.controlplane.identity.dto.response.ResetTicketResponse;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.common.security.TokenHasher;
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

    private final StringRedisTemplate redis;
    private final OtpProperties props;

    public ResetTicketResponse issue(UUID userId) {
        invalidate(userId);
        String rawToken = TokenHasher.newOpaqueToken();
        String tokenHash = TokenHasher.sha256Hex(rawToken);
        Duration ttl = props.resetTicketTtl();
        redis.opsForValue().set(TICKET_PREFIX + tokenHash, userId.toString(), ttl);
        redis.opsForValue().set(OWNER_PREFIX + userId, tokenHash, ttl);
        return new ResetTicketResponse(rawToken, ttl.toSeconds());
    }

    public UUID consume(String rawToken) {
        String userId = redis.opsForValue().getAndDelete(TICKET_PREFIX + TokenHasher.sha256Hex(rawToken));
        if (userId == null) {
            throw AuthException.oneTimeTokenInvalid();
        }
        redis.delete(OWNER_PREFIX + userId);
        return UUID.fromString(userId);
    }

    public void invalidate(UUID userId) {
        String tokenHash = redis.opsForValue().getAndDelete(OWNER_PREFIX + userId);
        if (tokenHash != null) {
            redis.delete(TICKET_PREFIX + tokenHash);
        }
    }
}
