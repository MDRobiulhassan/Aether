package com.aether.controlplane.identity.security;

import com.aether.controlplane.common.security.CustomUserDetails;
import com.aether.controlplane.identity.exception.AuthException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AuthUtil {

    public UUID getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails userDetails)) {
            throw AuthException.unauthenticated();
        }
        return userDetails.getId();
    }
}
