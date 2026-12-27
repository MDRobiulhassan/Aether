package com.aether.controlplane.common.ratelimit;

import com.aether.controlplane.common.exception.TooManyRequestsException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
class RedisRateLimitAdapter implements RateLimitPort {

    private static final String KEY_PREFIX = "rl:";

    @SuppressWarnings("rawtypes")
    private static final DefaultRedisScript<List> INCREMENT_SCRIPT = new DefaultRedisScript<>("""
        local requestCount = redis.call('INCR', KEYS[1])
        if requestCount == 1 then redis.call('EXPIRE', KEYS[1], ARGV[1]) end
        local secondsToLive = redis.call('TTL', KEYS[1])
        if secondsToLive < 0 then
            redis.call('EXPIRE', KEYS[1], ARGV[1])
            secondsToLive = tonumber(ARGV[1])
        end
        return {requestCount, secondsToLive}
        """, List.class);

    private final StringRedisTemplate redisTemplate;

    @Override
    public void enforceLimit(RateLimitRule rateLimitRule, String clientKey) {
        List<?> scriptResult;
        try {
            scriptResult = redisTemplate.execute(INCREMENT_SCRIPT,
                List.of(KEY_PREFIX + rateLimitRule.name() + ":" + clientKey),
                Long.toString(rateLimitRule.window().toSeconds()));
        } catch (DataAccessException exception) {
            log.error("Rate limiter unavailable, allowing request (rule {})", rateLimitRule.name(), exception);
            return;
        }
        if (scriptResult == null || scriptResult.size() < 2) {
            return;
        }
        long requestCount = ((Number) scriptResult.get(0)).longValue();
        long secondsToLive = ((Number) scriptResult.get(1)).longValue();
        if (requestCount > rateLimitRule.limit()) {
            throw new TooManyRequestsException(Duration.ofSeconds(Math.max(secondsToLive, 1)));
        }
    }
}
