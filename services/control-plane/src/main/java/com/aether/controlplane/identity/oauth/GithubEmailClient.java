package com.aether.controlplane.identity.oauth;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Component
@RequiredArgsConstructor
@Slf4j
public class GithubEmailClient {

    private final RestClient githubRestClient;

    public Optional<String> findPrimaryVerifiedEmail(String accessToken) {
        try {
            return fetchEmails(accessToken).stream()
                .filter(this::isPrimaryAndVerified)
                .map(emailEntry -> (String) emailEntry.get("email"))
                .filter(Objects::nonNull)
                .findFirst();
        } catch (RestClientException exception) {
            log.warn("GitHub email lookup failed: {}", exception.getMessage());
            throw new OAuth2AuthenticationException(
                new OAuth2Error("github_email_lookup_failed"),
                "Could not read GitHub emails",
                exception
            );
        }
    }

    private List<Map<String, Object>> fetchEmails(String accessToken) {
        List<Map<String, Object>> emailEntries = githubRestClient.get()
            .uri("/user/emails")
            .headers(headers -> headers.setBearerAuth(accessToken))
            .retrieve()
            .body(new ParameterizedTypeReference<>() {
            });
        return emailEntries == null ? List.of() : emailEntries;
    }

    private boolean isPrimaryAndVerified(Map<String, Object> emailEntry) {
        return Boolean.TRUE.equals(emailEntry.get("primary"))
            && Boolean.TRUE.equals(emailEntry.get("verified"));
    }
}
