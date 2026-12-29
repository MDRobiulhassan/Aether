package com.aether.controlplane.organization.dto.response.invite;

import java.time.Instant;
import java.util.UUID;

public record MemberResponse(UUID id, UUID userId, String name, String email, String role, Instant joinedAt) {
}
