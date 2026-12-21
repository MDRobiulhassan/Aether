package com.aether.controlplane.identity.component;

import com.aether.controlplane.identity.entity.OneTimeCode;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.OtpPurpose;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.repository.OneTimeCodeRepository;
import com.aether.controlplane.identity.security.OtpProperties;
import lombok.RequiredArgsConstructor;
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

    private final OneTimeCodeRepository repository;
    private final OtpProperties properties;
    private final OtpMailSender mailSender;

    @Transactional
    public void issue(User user, OtpPurpose purpose) {
        Instant now = Instant.now();
        Instant cooldownStart = now.minus(properties.resendCooldown());
        if (repository.existsByUserIdAndPurposeAndCreatedAtAfter(user.getId(), purpose, cooldownStart)) {
            return;
        }
        repository.invalidateActive(user.getId(), purpose, now);

        String rawCode = String.format("%06d", RANDOM.nextInt(CODE_BOUND));
        OneTimeCode code = new OneTimeCode();
        code.setUser(user);
        code.setPurpose(purpose);
        code.setCodeHash(hash(user.getId(), purpose, rawCode));
        code.setExpiresAt(now.plus(properties.ttl()));
        repository.save(code);

        mailSender.send(user.getEmail(), purpose, rawCode, properties.ttl());
    }

    @Transactional(noRollbackFor = AuthException.class)
    public void consume(UUID userId, OtpPurpose purpose, String rawCode) {
        Instant now = Instant.now();
        OneTimeCode code = repository.findActiveForUpdate(userId, purpose, now).stream()
            .findFirst()
            .orElseThrow(AuthException::oneTimeTokenInvalid);

        if (code.getAttempts() >= properties.maxAttempts()) {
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
            mac.init(new SecretKeySpec(properties.pepper().getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            byte[] digest = mac.doFinal((userId + ":" + purpose + ":" + rawCode).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC-SHA256 is not available", e);
        }
    }
}
