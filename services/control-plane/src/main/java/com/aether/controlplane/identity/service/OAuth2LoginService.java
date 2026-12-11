package com.aether.controlplane.identity.service;

import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import org.springframework.security.oauth2.core.user.OAuth2User;

public interface OAuth2LoginService {
    AuthTokensDTO login(String registrationId, OAuth2User oauthUser);
}
