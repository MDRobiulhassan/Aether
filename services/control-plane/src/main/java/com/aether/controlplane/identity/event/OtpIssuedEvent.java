package com.aether.controlplane.identity.event;

import com.aether.controlplane.identity.enums.OtpPurpose;

import java.time.Duration;

public record OtpIssuedEvent(String email, OtpPurpose purpose, String code, Duration ttl) {
}
