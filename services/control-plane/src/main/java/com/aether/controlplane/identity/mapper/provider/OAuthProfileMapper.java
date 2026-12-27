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

    public OAuthProfileDTO toOAuthProfile(String registrationId, OAuth2User oauthUser) {
        return switch (registrationId.toLowerCase(Locale.ROOT)) {
            case "google" -> fromGoogle(oauthUser);
            case "github" -> fromGithub(oauthUser);
            default -> throw AuthException.unauthenticated();
        };
    }

    private OAuthProfileDTO fromGoogle(OAuth2User oauthUser) {
        String email = oauthUser.getAttribute("email");
        String name = oauthUser.getAttribute("name");

        return new OAuthProfileDTO(
            AuthProvider.GOOGLE,
            oauthUser.getAttribute("sub"),
            email,
            Boolean.TRUE.equals(oauthUser.getAttribute("email_verified")),
            resolveDisplayName(name, extractLocalPart(email)),
            oauthUser.getAttribute("picture")
        );
    }

    private OAuthProfileDTO fromGithub(OAuth2User oauthUser) {
        Object githubId = oauthUser.getAttribute("id");
        String email = oauthUser.getAttribute("email");
        String name = oauthUser.getAttribute("name");
        String login = oauthUser.getAttribute("login");

        return new OAuthProfileDTO(
            AuthProvider.GITHUB,
            githubId == null ? null : githubId.toString(),
            email,
            Boolean.TRUE.equals(oauthUser.getAttribute("email_verified")),
            resolveDisplayName(name, login, extractLocalPart(email)),
            oauthUser.getAttribute("avatar_url")
        );
    }

    private String resolveDisplayName(String... candidates) {
        String displayName = Stream.of(candidates)
            .filter(Objects::nonNull)
            .map(String::trim)
            .filter(candidate -> !candidate.isEmpty())
            .findFirst()
            .orElse(DEFAULT_NAME);
        return displayName.substring(0, Math.min(displayName.length(), User.NAME_MAX_LENGTH));
    }

    private String extractLocalPart(String email) {
        return email == null ? null : email.split("@", 2)[0];
    }
}
