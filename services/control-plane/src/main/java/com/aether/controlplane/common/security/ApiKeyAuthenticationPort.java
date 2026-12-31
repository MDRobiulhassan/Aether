package com.aether.controlplane.common.security;

import java.util.Optional;

public interface ApiKeyAuthenticationPort {

    Optional<AuthenticatedApiKey> authenticate(String rawKey);
}
