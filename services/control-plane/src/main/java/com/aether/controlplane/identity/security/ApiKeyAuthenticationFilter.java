package com.aether.controlplane.identity.security;

import com.aether.controlplane.common.security.ApiKeyAuthenticationPort;
import com.aether.controlplane.common.security.AuthenticatedApiKey;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER_PREFIX = "Bearer aether_";
    private static final String BEARER_PREFIX = "Bearer ";

    private final ApiKeyAuthenticationPort apiKeyAuthenticationPort;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain) throws ServletException, IOException {
        String authorizationHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorizationHeader != null && authorizationHeader.startsWith(API_KEY_HEADER_PREFIX)) {
            String rawKey = authorizationHeader.substring(BEARER_PREFIX.length()).trim();
            apiKeyAuthenticationPort.authenticate(rawKey).ifPresent(this::establishAuthentication);
        }
        filterChain.doFilter(request, response);
    }

    private void establishAuthentication(AuthenticatedApiKey apiKey) {
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
            apiKey, null, List.of(new SimpleGrantedAuthority("ROLE_" + AuthenticatedApiKey.ROLE))));
        SecurityContextHolder.setContext(securityContext);
    }
}
