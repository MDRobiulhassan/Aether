package com.aether.controlplane.identity.credential;

import com.aether.controlplane.common.exception.ApiException;
import com.aether.controlplane.common.exception.ErrorCode;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class PasswordHasher {

    private static final int BCRYPT_MAX_BYTES = 72;
    private final PasswordEncoder passwordEncoder;

    private String timingDummyHash;

    @PostConstruct
    void initializeTimingDummyHash() {
        this.timingDummyHash = passwordEncoder.encode("timing-equalizer-not-a-real-password");
    }

    public String hashConfirmed(String rawPassword, String confirmation) {
        if (!rawPassword.equals(confirmation)) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "Passwords do not match.")
                .withExtension("field", "confirmPassword");
        }
        return hash(rawPassword);
    }

    public String hash(String rawPassword) {
        if (exceedsBcryptLimit(rawPassword)) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED, "Password must be at most 72 bytes.")
                .withExtension("field", "password");
        }
        return passwordEncoder.encode(rawPassword);
    }

    public boolean matches(String rawPassword, String storedHash) {
        String hashToCheck = storedHash != null ? storedHash : timingDummyHash;
        boolean passwordMatches = !exceedsBcryptLimit(rawPassword)
            && passwordEncoder.matches(rawPassword, hashToCheck);
        return storedHash != null && passwordMatches;
    }

    private boolean exceedsBcryptLimit(String rawPassword) {
        return rawPassword.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES;
    }
}
