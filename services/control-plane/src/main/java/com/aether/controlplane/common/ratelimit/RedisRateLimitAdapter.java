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

    @SuppressWarnings("rawtypes")
    private static final DefaultRedisScript<List> INCREMENT = new DefaultRedisScript<>("""
        local count = redis.call('INCR', KEYS[1])
        if count == 1 then redis.call('EXPIRE', KEYS[1], ARGV[1]) end
        local ttl = redis.call('TTL', KEYS[1])
        if ttl < 0 then
            redis.call('EXPIRE', KEYS[1], ARGV[1])
            ttl = tonumber(ARGV[1])
        end
        return {count, ttl}
        """, List.class);

    private final StringRedisTemplate redis;

    @Override
    public void check(RateLimitRule rule, String key) {
        List<?> result;
        try {
            result = redis.execute(INCREMENT,
                List.of("rl:" + rule.name() + ":" + key),
                Long.toString(rule.window().toSeconds()));
        } catch (DataAccessException e) {
            log.error("Rate limiter unavailable, allowing request (rule {})", rule.name(), e);
            return;
        }
        if (result == null || result.size() < 2) {
            return;
        }
        long count = ((Number) result.get(0)).longValue();
        long ttl = ((Number) result.get(1)).longValue();
        if (count > rule.limit()) {
            throw new TooManyRequestsException(Duration.ofSeconds(Math.max(ttl, 1)));
        }
    }
}
