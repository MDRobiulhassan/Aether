package com.aether.controlplane.identity.config;

import com.aether.controlplane.common.ratelimit.RateLimitPort;
import com.aether.controlplane.common.security.ApiKeyAuthenticationPort;
import com.aether.controlplane.common.security.AuthenticatedUser;
import com.aether.controlplane.common.tenant.TenantAccessPort;
import com.aether.controlplane.common.tenant.TenantContextFilter;
import com.aether.controlplane.identity.oauth.OAuth2FailureHandler;
import com.aether.controlplane.identity.oauth.OAuth2SuccessHandler;
import com.aether.controlplane.identity.oauth.RedisAuthorizationRequestRepository;
import com.aether.controlplane.identity.ratelimit.AuthRateLimitFilter;
import com.aether.controlplane.identity.security.ApiKeyAuthenticationFilter;
import com.aether.controlplane.identity.security.DelegatingSecurityErrorHandler;
import com.aether.controlplane.identity.security.JwtAuthFilter;
import com.aether.controlplane.identity.security.UserPrincipalLoader;
import com.aether.controlplane.identity.service.CustomOAuth2UserService;
import com.aether.controlplane.identity.token.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties({JwtProperties.class, OtpProperties.class})
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String[] PUBLIC_ENDPOINTS = {
        "/api/v1/auth/signup",
        "/api/v1/auth/login",
        "/api/v1/auth/refresh",
        "/api/v1/auth/logout",
        "/api/v1/auth/verify-email",
        "/api/v1/auth/verify-email/resend",
        "/api/v1/auth/forgot-password",
        "/api/v1/auth/verify-otp",
        "/api/v1/auth/reset-password",
        "/api/v1/auth/oauth2/**",
        "/actuator/health", "/actuator/health/**",
        "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html"
    };

    private static final String[] API_KEY_ENDPOINTS = {
        "/api/v1/projects/**"
    };

    private final JwtTokenProvider jwtTokenProvider;
    private final UserPrincipalLoader userPrincipalLoader;
    private final RateLimitPort rateLimitPort;
    private final ApiKeyAuthenticationPort apiKeyAuthenticationPort;
    private final OAuth2SuccessHandler oAuth2SuccessHandler;
    private final OAuth2FailureHandler oAuth2FailureHandler;
    private final CustomOAuth2UserService customOAuth2UserService;
    private final RedisAuthorizationRequestRepository authorizationRequestRepository;
    private final DelegatingSecurityErrorHandler securityErrorHandler;

    @Bean
    SecurityFilterChain securityFilterChain(
        HttpSecurity httpSecurity,
        TenantAccessPort tenantAccessPort,
        @Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver) throws Exception {
        httpSecurity
            .cors(Customizer.withDefaults())
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(sessionManagement ->
                sessionManagement.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(exceptionHandling -> exceptionHandling
                .authenticationEntryPoint(securityErrorHandler)
                .accessDeniedHandler(securityErrorHandler))
            .authorizeHttpRequests(authorization -> authorization
                .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                .requestMatchers(API_KEY_ENDPOINTS).authenticated()
                .anyRequest().hasRole(AuthenticatedUser.ROLE))
            .oauth2Login(oauth2Login -> oauth2Login
                .authorizationEndpoint(endpoint -> endpoint
                    .baseUri("/api/v1/auth/oauth2")
                    .authorizationRequestRepository(authorizationRequestRepository))
                .redirectionEndpoint(endpoint -> endpoint.baseUri("/api/v1/auth/oauth2/callback/*"))
                .userInfoEndpoint(endpoint -> endpoint.userService(customOAuth2UserService))
                .successHandler(oAuth2SuccessHandler)
                .failureHandler(oAuth2FailureHandler))
            .addFilterBefore(new JwtAuthFilter(jwtTokenProvider, userPrincipalLoader),
                UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(new AuthRateLimitFilter(rateLimitPort, securityErrorHandler),
                JwtAuthFilter.class)
            .addFilterBefore(new ApiKeyAuthenticationFilter(apiKeyAuthenticationPort),
                JwtAuthFilter.class)
            .addFilterAfter(new TenantContextFilter(tenantAccessPort, exceptionResolver),
                JwtAuthFilter.class);
        return httpSecurity.build();
    }
}
