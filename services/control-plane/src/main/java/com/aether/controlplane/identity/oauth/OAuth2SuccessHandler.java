package com.aether.controlplane.identity.oauth;

import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.security.AuthenticationCookieWriter;
import com.aether.controlplane.identity.service.OAuth2LoginService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final OAuth2LoginService oAuth2LoginService;
    private final AuthenticationCookieWriter authenticationCookieWriter;

    @Value("${aether.frontend-url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(@NonNull HttpServletRequest request,
                                        @NonNull HttpServletResponse response,
                                        @NonNull Authentication authentication) throws IOException {
        try {
            OAuth2AuthenticationToken authenticationToken = (OAuth2AuthenticationToken) authentication;
            AuthTokensDTO tokens = oAuth2LoginService.login(
                authenticationToken.getAuthorizedClientRegistrationId(), authenticationToken.getPrincipal());

            authenticationCookieWriter.addAuthCookies(response, tokens.accessToken(), tokens.refreshToken());
            redirectToFrontend(response, null);
        } catch (RuntimeException exception) {
            log.warn("OAuth2 login rejected: {}", exception.getMessage());
            redirectToFrontend(response, "login_failed");
        }
    }

    private void redirectToFrontend(HttpServletResponse response, String errorCode) throws IOException {
        UriComponentsBuilder targetBuilder =
            UriComponentsBuilder.fromUriString(frontendUrl).path("/auth/callback");
        if (errorCode != null) {
            targetBuilder.queryParam("error", errorCode);
        }
        response.sendRedirect(targetBuilder.build().toUriString());
    }
}
