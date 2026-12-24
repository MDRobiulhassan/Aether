package com.aether.controlplane.identity.token;

import java.time.Instant;
import java.util.UUID;

public record AccessTokenClaims(UUID userId, Instant issuedAt) {
}
