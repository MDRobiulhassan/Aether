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
        return switch (registrationId.toLowerCase(Locale.ROOT)) {
            case "google" -> fromGoogle(user);
            case "github" -> fromGithub(user);
            default -> throw AuthException.unauthenticated();
        };
    }

    private OAuthProfileDTO fromGoogle(OAuth2User user) {
        return new OAuthProfileDTO(
            AuthProvider.GOOGLE,
            user.getAttribute("sub"),
            user.getAttribute("email"),
            Boolean.TRUE.equals(user.getAttribute("email_verified")),
            user.getAttribute("name"),
            user.getAttribute("picture")
        );
    }

    private OAuthProfileDTO fromGithub(OAuth2User user) {
        Object id = user.getAttribute("id");
        String name = user.getAttribute("name");
        String login = user.getAttribute("login");

        return new OAuthProfileDTO(
            AuthProvider.GITHUB,
            id == null ? null : id.toString(),
            user.getAttribute("email"),
            Boolean.TRUE.equals(user.getAttribute("email_verified")),
            name != null && !name.isBlank() ? name : login,
            user.getAttribute("avatar_url")
        );
    }
}
