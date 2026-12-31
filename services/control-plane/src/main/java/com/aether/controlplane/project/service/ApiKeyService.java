package com.aether.controlplane.project.service;

import com.aether.controlplane.common.dto.PageResponse;
import com.aether.controlplane.project.dto.request.apikey.CreateApiKeyRequest;
import com.aether.controlplane.project.dto.response.apikey.ApiKeyResponse;
import com.aether.controlplane.project.dto.response.apikey.CreatedApiKeyResponse;

import java.util.UUID;

public interface ApiKeyService {

    CreatedApiKeyResponse createApiKey(CreateApiKeyRequest request);

    PageResponse<ApiKeyResponse> listApiKeys(int pageNumber, int pageSize);

    void revokeApiKey(UUID apiKeyId);
}
