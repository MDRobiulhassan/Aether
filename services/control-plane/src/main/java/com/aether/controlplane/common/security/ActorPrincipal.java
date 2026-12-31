package com.aether.controlplane.common.security;

public sealed interface ActorPrincipal permits AuthenticatedUser, AuthenticatedApiKey {
}
