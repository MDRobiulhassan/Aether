package com.aether.controlplane.identity.credential;

import com.aether.controlplane.identity.config.OtpProperties;
import com.aether.controlplane.identity.entity.OneTimeCode;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.OtpPurpose;
import com.aether.controlplane.identity.event.OtpIssuedEvent;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.mapper.entity.OneTimeCodeMapper;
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
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final OneTimeCodeRepository oneTimeCodeRepository;
    private final OtpProperties otpProperties;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public void issue(User user, OtpPurpose purpose) {
        Instant now = Instant.now();
        Instant cooldownStart = now.minus(otpProperties.resendCooldown());
        if (oneTimeCodeRepository.existsByUserIdAndPurposeAndCreatedAtAfter(user.getId(), purpose, cooldownStart)) {
            return;
        }
        oneTimeCodeRepository.invalidateActive(user.getId(), purpose, now);

        String rawCode = String.format("%06d", SECURE_RANDOM.nextInt(CODE_BOUND));
        OneTimeCode oneTimeCode = OneTimeCodeMapper.toEntity(
            user, purpose, computeCodeHash(user.getId(), purpose, rawCode), now.plus(otpProperties.ttl()));
        oneTimeCodeRepository.save(oneTimeCode);
        eventPublisher.publishEvent(new OtpIssuedEvent(user.getEmail(), purpose, rawCode, otpProperties.ttl()));
    }

    @Transactional(noRollbackFor = AuthException.class)
    public void consume(UUID userId, OtpPurpose purpose, String rawCode) {
        Instant now = Instant.now();
        OneTimeCode oneTimeCode = oneTimeCodeRepository.findActiveForUpdate(userId, purpose, now).stream()
            .findFirst()
            .orElseThrow(AuthException::oneTimeTokenInvalid);

        if (oneTimeCode.getAttempts() >= otpProperties.maxAttempts()) {
            throw AuthException.oneTimeTokenInvalid();
        }
        if (!isCodeMatching(oneTimeCode, userId, purpose, rawCode)) {
            oneTimeCode.setAttempts((short) (oneTimeCode.getAttempts() + 1));
            throw AuthException.oneTimeTokenInvalid();
        }
        oneTimeCode.setUsedAt(now);
    }

    private boolean isCodeMatching(OneTimeCode oneTimeCode, UUID userId, OtpPurpose purpose, String rawCode) {
        byte[] expectedHash = oneTimeCode.getCodeHash().getBytes(StandardCharsets.UTF_8);
        byte[] actualHash = computeCodeHash(userId, purpose, rawCode).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(expectedHash, actualHash);
    }

    private String computeCodeHash(UUID userId, OtpPurpose purpose, String rawCode) {
        try {
            Mac messageAuthenticationCode = Mac.getInstance(HMAC_ALGORITHM);
            messageAuthenticationCode.init(new SecretKeySpec(
                otpProperties.pepper().getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            byte[] digest = messageAuthenticationCode.doFinal(
                (userId + ":" + purpose + ":" + rawCode).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("HMAC-SHA256 is not available", exception);
        }
    }
}
