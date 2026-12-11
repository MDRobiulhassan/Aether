package com.aether.controlplane.identity.mapper.provider;

import com.aether.controlplane.identity.dto.internal.OAuthProfileDTO;
import com.aether.controlplane.identity.enums.AuthProvider;
import com.aether.controlplane.identity.exception.AuthException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class OAuthProfileMapper {

    public OAuthProfileDTO from(String registrationId, OAuth2User user) {
        if (!"google".equals(registrationId.toLowerCase(Locale.ROOT))) {
            throw AuthException.unauthenticated();
        }

        return new OAuthProfileDTO(
            AuthProvider.GOOGLE,
            user.getAttribute("sub"),
            user.getAttribute("email"),
            Boolean.TRUE.equals(user.getAttribute("email_verified")),
            user.getAttribute("name"),
            user.getAttribute("picture")
        );
    }
}
