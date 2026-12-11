package com.aether.controlplane.identity.handler;

import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.security.AuthenticationCookieWriter;
import com.aether.controlplane.identity.service.OAuth2LoginService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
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
    private final AuthenticationCookieWriter cookieWriter;

    @Value("${aether.frontend-url}")
    private String frontendUrl;

    @Override
    public void onAuthenticationSuccess(@NonNull HttpServletRequest request,
                                        @NonNull HttpServletResponse response,
                                        @NonNull Authentication authentication) throws IOException {
        try {
            OAuth2AuthenticationToken token = (OAuth2AuthenticationToken) authentication;
            AuthTokensDTO tokens = oAuth2LoginService.login(token.getAuthorizedClientRegistrationId(), token.getPrincipal());

            cookieWriter.addAuthCookies(response, tokens.accessToken(), tokens.refreshToken());
            redirect(response, null);
        } catch (RuntimeException e) {
            log.warn("OAuth2 login rejected: {}", e.getMessage());
            redirect(response, "login_failed");
        } finally {
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
            }
        }
    }

    private void redirect(HttpServletResponse response, String error) throws IOException {
        UriComponentsBuilder target = UriComponentsBuilder.fromUriString(frontendUrl).path("/auth/callback");
        if (error != null) {
            target.queryParam("error", error);
        }
        response.sendRedirect(target.build().toUriString());
    }
}
