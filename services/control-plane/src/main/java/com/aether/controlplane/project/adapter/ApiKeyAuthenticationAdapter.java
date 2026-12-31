package com.aether.controlplane.project.adapter;

import com.aether.controlplane.common.security.ApiKeyAuthenticationPort;
import com.aether.controlplane.common.security.AuthenticatedApiKey;
import com.aether.controlplane.common.security.TokenHasher;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class ApiKeyAuthenticationAdapter implements ApiKeyAuthenticationPort {

    private static final String FIND_ACTIVE_KEY_QUERY = """
        SELECT id, organization_id, project_id, scopes
        FROM auth_find_api_key(?)
        WHERE revoked_at IS NULL AND (expires_at IS NULL OR expires_at > ?)
        """;

    private final JdbcTemplate jdbcTemplate;

    @Override
    public Optional<AuthenticatedApiKey> authenticate(String rawKey) {
        return jdbcTemplate.query(FIND_ACTIVE_KEY_QUERY, this::mapApiKey,
                TokenHasher.sha256Hex(rawKey), OffsetDateTime.now())
            .stream()
            .findFirst();
    }

    private AuthenticatedApiKey mapApiKey(ResultSet resultSet, int rowNumber) throws SQLException {
        String[] scopes = (String[]) resultSet.getArray("scopes").getArray();
        return new AuthenticatedApiKey(
            resultSet.getObject("id", UUID.class),
            resultSet.getObject("organization_id", UUID.class),
            resultSet.getObject("project_id", UUID.class),
            Set.of(scopes));
    }
}
