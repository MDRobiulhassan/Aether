package com.aether.controlplane.identity.mapper.provider;

import com.aether.controlplane.identity.dto.internal.OAuthProfileDTO;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.AuthProvider;
import com.aether.controlplane.identity.exception.AuthException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;

@Component
public class OAuthProfileMapper {

    private static final String DEFAULT_NAME = "Aether user";

    public OAuthProfileDTO from(String registrationId, OAuth2User user) {
        return switch (registrationId.toLowerCase(Locale.ROOT)) {
            case "google" -> fromGoogle(user);
            case "github" -> fromGithub(user);
            default -> throw AuthException.unauthenticated();
        };
    }

    private OAuthProfileDTO fromGoogle(OAuth2User user) {
        String email = user.getAttribute("email");
        String name = user.getAttribute("name");

        return new OAuthProfileDTO(
            AuthProvider.GOOGLE,
            user.getAttribute("sub"),
            email,
            Boolean.TRUE.equals(user.getAttribute("email_verified")),
            displayName(name, localPart(email)),
            user.getAttribute("picture")
        );
    }

    private OAuthProfileDTO fromGithub(OAuth2User user) {
        Object id = user.getAttribute("id");
        String email = user.getAttribute("email");
        String name = user.getAttribute("name");
        String login = user.getAttribute("login");

        return new OAuthProfileDTO(
            AuthProvider.GITHUB,
            id == null ? null : id.toString(),
            email,
            Boolean.TRUE.equals(user.getAttribute("email_verified")),
            displayName(name, login, localPart(email)),
            user.getAttribute("avatar_url")
        );
    }

    private String displayName(String... candidates) {
        String name = Stream.of(candidates)
            .filter(Objects::nonNull)
            .map(String::trim)
            .filter(candidate -> !candidate.isEmpty())
            .findFirst()
            .orElse(DEFAULT_NAME);
        return name.substring(0, Math.min(name.length(), User.NAME_MAX_LENGTH));
    }

    private String localPart(String email) {
        return email == null ? null : email.split("@", 2)[0];
    }
}
