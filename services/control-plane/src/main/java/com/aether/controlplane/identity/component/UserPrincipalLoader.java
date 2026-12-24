package com.aether.controlplane.identity.component;

import com.aether.controlplane.common.security.AuthenticatedUser;
import com.aether.controlplane.identity.enums.UserStatus;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.security.AccessTokenClaims;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class UserPrincipalLoader {

    private final UserRepository userRepository;

    public Optional<AuthenticatedUser> load(AccessTokenClaims claims) {
        return userRepository.findById(claims.userId())
            .filter(user -> user.getStatus() == UserStatus.ACTIVE)
            .filter(user -> !user.isTokenRevoked(claims.issuedAt()))
            .map(user -> new AuthenticatedUser(user.getId()));
    }
}
