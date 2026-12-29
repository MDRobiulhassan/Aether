package com.aether.controlplane.organization.dto.response.invite;

import java.time.Instant;
import java.util.UUID;

public record InvitationResponse(UUID id, String email, String role, Instant expiresAt) {
}
