package com.aether.controlplane.identity.oauth;

import com.aether.controlplane.identity.security.CookieUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.client.web.AuthorizationRequestRepository;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;
import org.springframework.security.oauth2.core.endpoint.OAuth2ParameterNames;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import java.io.*;
import java.time.Duration;
import java.util.Base64;

@Component
@RequiredArgsConstructor
public class RedisAuthorizationRequestRepository
    implements AuthorizationRequestRepository<OAuth2AuthorizationRequest> {

    private static final String KEY_PREFIX = "oauth2:request:";
    private static final Duration TTL = Duration.ofMinutes(5);
    private static final ObjectInputFilter FILTER =
        ObjectInputFilter.Config.createFilter("java.**;org.springframework.security.**;!*");

    private final StringRedisTemplate redis;
    private final CookieUtil cookieUtil;

    @Override
    public OAuth2AuthorizationRequest loadAuthorizationRequest(HttpServletRequest request) {
        String state = boundState(request);
        return state == null ? null : deserialize(redis.opsForValue().get(KEY_PREFIX + state));
    }

    @Override
    public void saveAuthorizationRequest(OAuth2AuthorizationRequest authorizationRequest,
                                         HttpServletRequest request, HttpServletResponse response) {
        if (authorizationRequest == null) {
            removeAuthorizationRequest(request, response);
            return;
        }
        String state = authorizationRequest.getState();
        redis.opsForValue().set(KEY_PREFIX + state, serialize(authorizationRequest), TTL);
        response.addHeader(HttpHeaders.SET_COOKIE, cookieUtil.createOAuthStateCookie(state, TTL).toString());
    }

    @Override
    public OAuth2AuthorizationRequest removeAuthorizationRequest(HttpServletRequest request,
                                                                 HttpServletResponse response) {
        String state = boundState(request);
        if (state == null) {
            return null;
        }
        response.addHeader(HttpHeaders.SET_COOKIE,
            cookieUtil.createOAuthStateCookie("", Duration.ZERO).toString());
        return deserialize(redis.opsForValue().getAndDelete(KEY_PREFIX + state));
    }

    private String boundState(HttpServletRequest request) {
        String state = request.getParameter(OAuth2ParameterNames.STATE);
        Cookie cookie = WebUtils.getCookie(request, CookieUtil.OAUTH_STATE_COOKIE);
        return state != null && cookie != null && state.equals(cookie.getValue()) ? state : null;
    }

    private String serialize(OAuth2AuthorizationRequest authorizationRequest) {
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
             ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(authorizationRequest);
            out.flush();
            return Base64.getEncoder().encodeToString(bytes.toByteArray());
        } catch (IOException e) {
            throw new IllegalStateException("Could not serialize authorization request", e);
        }
    }

    private OAuth2AuthorizationRequest deserialize(String value) {
        if (value == null) {
            return null;
        }
        try (ObjectInputStream in = new ObjectInputStream(
            new ByteArrayInputStream(Base64.getDecoder().decode(value)))) {
            in.setObjectInputFilter(FILTER);
            return (OAuth2AuthorizationRequest) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Could not read authorization request", e);
        }
    }
}
