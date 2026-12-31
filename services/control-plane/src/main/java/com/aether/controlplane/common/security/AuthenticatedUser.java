package com.aether.controlplane.common.security;

import java.util.UUID;

public record AuthenticatedUser(UUID id) implements ActorPrincipal {

    public static final String ROLE = "USER";
}
