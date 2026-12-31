package com.aether.controlplane.project.component;

import com.aether.controlplane.common.security.TokenHasher;
import com.aether.controlplane.project.dto.internal.GeneratedApiKeyDTO;
import org.springframework.stereotype.Component;

@Component
public class ApiKeyGenerator {

    private static final String KEY_MARKER = "aether_";
    private static final int VISIBLE_SECRET_LENGTH = 8;

    public GeneratedApiKeyDTO generate() {
        String rawKey = KEY_MARKER + TokenHasher.newOpaqueToken();
        String keyPrefix = rawKey.substring(0, KEY_MARKER.length() + VISIBLE_SECRET_LENGTH);
        return new GeneratedApiKeyDTO(rawKey, keyPrefix, TokenHasher.sha256Hex(rawKey));
    }
}
