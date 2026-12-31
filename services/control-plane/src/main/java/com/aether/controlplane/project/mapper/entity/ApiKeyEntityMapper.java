package com.aether.controlplane.project.mapper.entity;

import com.aether.controlplane.organization.entity.Organization;
import com.aether.controlplane.project.dto.internal.GeneratedApiKeyDTO;
import com.aether.controlplane.project.dto.request.apikey.CreateApiKeyRequest;
import com.aether.controlplane.project.entity.ApiKey;
import com.aether.controlplane.project.entity.Project;
import com.aether.controlplane.project.enums.ApiKeyScope;
import lombok.experimental.UtilityClass;

import java.util.ArrayList;
import java.util.stream.Collectors;

@UtilityClass
public class ApiKeyEntityMapper {

    public static ApiKey toEntity(Organization organization, Project project,
                                  CreateApiKeyRequest request, GeneratedApiKeyDTO generatedKey) {
        ApiKey apiKey = new ApiKey();
        apiKey.setOrganization(organization);
        apiKey.setProject(project);
        apiKey.setName(request.name().trim());
        apiKey.setKeyPrefix(generatedKey.keyPrefix());
        apiKey.setKeyHash(generatedKey.keyHash());
        apiKey.setScopes(request.scopes().stream()
            .map(ApiKeyScope::getCode)
            .sorted()
            .collect(Collectors.toCollection(ArrayList::new)));
        apiKey.setExpiresAt(request.expiresAt());
        return apiKey;
    }
}
