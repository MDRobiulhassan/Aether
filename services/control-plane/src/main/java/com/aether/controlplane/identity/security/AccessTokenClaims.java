package com.aether.controlplane.identity.security;

import java.time.Instant;
import java.util.UUID;

public record AccessTokenClaims(UUID userId, Instant issuedAt) {
}
