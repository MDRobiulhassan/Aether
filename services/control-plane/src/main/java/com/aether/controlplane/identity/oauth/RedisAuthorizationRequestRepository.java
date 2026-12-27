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
    private static final Duration REQUEST_TIME_TO_LIVE = Duration.ofMinutes(5);
    private static final ObjectInputFilter DESERIALIZATION_FILTER =
        ObjectInputFilter.Config.createFilter("java.**;org.springframework.security.**;!*");

    private final StringRedisTemplate redisTemplate;
    private final CookieUtil cookieUtil;

    @Override
    public OAuth2AuthorizationRequest loadAuthorizationRequest(HttpServletRequest request) {
        String state = findCookieBoundState(request);
        return state == null ? null : deserialize(redisTemplate.opsForValue().get(KEY_PREFIX + state));
    }

    @Override
    public void saveAuthorizationRequest(OAuth2AuthorizationRequest authorizationRequest,
                                         HttpServletRequest request, HttpServletResponse response) {
        if (authorizationRequest == null) {
            removeAuthorizationRequest(request, response);
            return;
        }
        String state = authorizationRequest.getState();
        redisTemplate.opsForValue()
            .set(KEY_PREFIX + state, serialize(authorizationRequest), REQUEST_TIME_TO_LIVE);
        response.addHeader(HttpHeaders.SET_COOKIE,
            cookieUtil.createOAuthStateCookie(state, REQUEST_TIME_TO_LIVE).toString());
    }

    @Override
    public OAuth2AuthorizationRequest removeAuthorizationRequest(HttpServletRequest request,
                                                                 HttpServletResponse response) {
        String state = findCookieBoundState(request);
        if (state == null) {
            return null;
        }
        response.addHeader(HttpHeaders.SET_COOKIE,
            cookieUtil.createOAuthStateCookie("", Duration.ZERO).toString());
        return deserialize(redisTemplate.opsForValue().getAndDelete(KEY_PREFIX + state));
    }

    private String findCookieBoundState(HttpServletRequest request) {
        String state = request.getParameter(OAuth2ParameterNames.STATE);
        Cookie cookie = WebUtils.getCookie(request, CookieUtil.OAUTH_STATE_COOKIE);
        return state != null && cookie != null && state.equals(cookie.getValue()) ? state : null;
    }

    private String serialize(OAuth2AuthorizationRequest authorizationRequest) {
        try (ByteArrayOutputStream byteOutputStream = new ByteArrayOutputStream();
             ObjectOutputStream objectOutputStream = new ObjectOutputStream(byteOutputStream)) {
            objectOutputStream.writeObject(authorizationRequest);
            objectOutputStream.flush();
            return Base64.getEncoder().encodeToString(byteOutputStream.toByteArray());
        } catch (IOException exception) {
            throw new IllegalStateException("Could not serialize authorization request", exception);
        }
    }

    private OAuth2AuthorizationRequest deserialize(String serializedRequest) {
        if (serializedRequest == null) {
            return null;
        }
        try (ObjectInputStream objectInputStream = new ObjectInputStream(
            new ByteArrayInputStream(Base64.getDecoder().decode(serializedRequest)))) {
            objectInputStream.setObjectInputFilter(DESERIALIZATION_FILTER);
            return (OAuth2AuthorizationRequest) objectInputStream.readObject();
        } catch (IOException | ClassNotFoundException exception) {
            throw new IllegalStateException("Could not read authorization request", exception);
        }
    }
}
