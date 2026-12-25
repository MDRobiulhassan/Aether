package com.aether.controlplane.organization.event;

import java.time.Duration;

public record InvitationCreatedEvent(String email, String organizationName, String token, Duration ttl) {
}
