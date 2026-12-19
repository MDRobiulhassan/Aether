
package com.aether.controlplane.identity.component;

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
                .map(email -> (String) email.get("email"))
                .filter(Objects::nonNull)
                .findFirst();
        } catch (RestClientException e) {
            log.warn("GitHub email lookup failed: {}", e.getMessage());
            throw new OAuth2AuthenticationException(
                new OAuth2Error("github_email_lookup_failed"),
                "Could not read GitHub emails",
                e
            );
        }
    }

    private List<Map<String, Object>> fetchEmails(String accessToken) {
        List<Map<String, Object>> emails = ((RestClient.RequestHeadersSpec<?>) githubRestClient.get()
            .uri("/user/emails")
            .headers(headers -> headers.setBearerAuth(accessToken)))
            .retrieve()
            .body(new ParameterizedTypeReference<>() {
            });
        return emails == null ? List.of() : emails;
    }


    private boolean isPrimaryAndVerified(Map<String, Object> email) {
        return Boolean.TRUE.equals(email.get("primary"))
            && Boolean.TRUE.equals(email.get("verified"));
    }
}
