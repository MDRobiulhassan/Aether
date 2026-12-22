package com.aether.controlplane.identity.component;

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

    private static final String KEY_PREFIX = "pwreset:";

    private final StringRedisTemplate redis;
    private final OtpProperties props;

    public ResetTicketResponse issue(UUID userId) {
        String rawToken = TokenHasher.newOpaqueToken();
        Duration ttl = props.resetTicketTtl();
        redis.opsForValue().set(key(rawToken), userId.toString(), ttl);
        return new ResetTicketResponse(rawToken, ttl.toSeconds());
    }

    public UUID consume(String rawToken) {
        String userId = redis.opsForValue().getAndDelete(key(rawToken));
        if (userId == null) {
            throw AuthException.oneTimeTokenInvalid();
        }
        return UUID.fromString(userId);
    }

    private String key(String rawToken) {
        return KEY_PREFIX + TokenHasher.sha256Hex(rawToken);
    }
}
