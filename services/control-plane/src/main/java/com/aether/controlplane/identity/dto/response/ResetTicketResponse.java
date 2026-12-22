package com.aether.controlplane.identity.dto.response;

public record ResetTicketResponse(String resetToken, long expiresInSeconds) {
}
