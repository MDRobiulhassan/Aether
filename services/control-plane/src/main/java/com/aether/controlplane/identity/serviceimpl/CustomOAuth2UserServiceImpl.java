package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.identity.component.GithubEmailClient;
import com.aether.controlplane.identity.service.CustomOAuth2UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserServiceImpl implements CustomOAuth2UserService {

    private static final String GITHUB = "github";
    private final GithubEmailClient githubEmailClient;
    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User user = delegate.loadUser(request);
        if (!isGithub(request)) {
            return user;
        }
        return withVerifiedGithubEmail(request, user);
    }

    private boolean isGithub(OAuth2UserRequest request) {
        return GITHUB.equalsIgnoreCase(request.getClientRegistration().getRegistrationId());
    }

    private OAuth2User withVerifiedGithubEmail(OAuth2UserRequest request, OAuth2User user) {
        Map<String, Object> attributes = new HashMap<>(user.getAttributes());
        attributes.remove("email");
        attributes.put("email_verified", false);

        githubEmailClient.findPrimaryVerifiedEmail(request.getAccessToken().getTokenValue())
            .ifPresent(email -> {
                attributes.put("email", email);
                attributes.put("email_verified", true);
            });

        return new DefaultOAuth2User(user.getAuthorities(), attributes, nameAttributeKey(request));
    }

    private String nameAttributeKey(OAuth2UserRequest request) {
        return request.getClientRegistration()
            .getProviderDetails()
            .getUserInfoEndpoint()
            .getUserNameAttributeName();
    }
}
