package com.aether.controlplane.identity.credential;

import com.aether.controlplane.identity.entity.OneTimeCode;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.OtpPurpose;
import com.aether.controlplane.identity.event.OtpIssuedEvent;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.mapper.entity.OneTimeCodeMapper;
import com.aether.controlplane.identity.config.OtpProperties;
import com.aether.controlplane.identity.repository.OneTimeCodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class OneTimeCodeManager {

    private static final String HMAC_ALGORITHM = "HmacSHA256";
    private static final int CODE_BOUND = 1_000_000;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final OneTimeCodeRepository otpRepository;
    private final OtpProperties otpProperties;
    private final ApplicationEventPublisher events;

    @Transactional
    public void issue(User user, OtpPurpose purpose) {
        Instant now = Instant.now();
        Instant cooldownStart = now.minus(otpProperties.resendCooldown());
        if (otpRepository.existsByUserIdAndPurposeAndCreatedAtAfter(
            user.getId(), purpose, cooldownStart)) {
            return;
        }
        otpRepository.invalidateActive(user.getId(), purpose, now);

        String rawCode = String.format("%06d", RANDOM.nextInt(CODE_BOUND));
        OneTimeCode code = OneTimeCodeMapper.toEntity(
            user,
            purpose,
            hash(user.getId(), purpose, rawCode),
            now.plus(otpProperties.ttl())
        );
        otpRepository.save(code);
        events.publishEvent(new OtpIssuedEvent(user.getEmail(), purpose, rawCode, otpProperties.ttl()));
    }

    @Transactional(noRollbackFor = AuthException.class)
    public void consume(UUID userId, OtpPurpose purpose, String rawCode) {
        Instant now = Instant.now();
        OneTimeCode code = otpRepository.findActiveForUpdate(userId, purpose, now).stream()
            .findFirst()
            .orElseThrow(AuthException::oneTimeTokenInvalid);

        if (code.getAttempts() >= otpProperties.maxAttempts()) {
            throw AuthException.oneTimeTokenInvalid();
        }
        if (!matches(code, userId, purpose, rawCode)) {
            code.setAttempts((short) (code.getAttempts() + 1));
            throw AuthException.oneTimeTokenInvalid();
        }
        code.setUsedAt(now);
    }

    private boolean matches(OneTimeCode code, UUID userId, OtpPurpose purpose, String rawCode) {
        byte[] expected = code.getCodeHash().getBytes(StandardCharsets.UTF_8);
        byte[] actual = hash(userId, purpose, rawCode).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expected, actual);
    }

    private String hash(UUID userId, OtpPurpose purpose, String rawCode) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(otpProperties.pepper().getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            byte[] digest = mac.doFinal((userId + ":" + purpose + ":" + rawCode).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC-SHA256 is not available", e);
        }
    }
}
