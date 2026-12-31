package com.aether.controlplane.project.serviceimpl;

import com.aether.controlplane.audit.enums.AuditAction;
import com.aether.controlplane.audit.event.AuditEvent;
import com.aether.controlplane.common.dto.PageResponse;
import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.common.tenant.TenantContext;
import com.aether.controlplane.organization.entity.Organization;
import com.aether.controlplane.organization.repository.OrganizationRepository;
import com.aether.controlplane.project.component.ApiKeyGenerator;
import com.aether.controlplane.project.component.ProjectFinder;
import com.aether.controlplane.project.dto.internal.GeneratedApiKeyDTO;
import com.aether.controlplane.project.dto.request.apikey.CreateApiKeyRequest;
import com.aether.controlplane.project.dto.response.apikey.ApiKeyResponse;
import com.aether.controlplane.project.dto.response.apikey.CreatedApiKeyResponse;
import com.aether.controlplane.project.entity.ApiKey;
import com.aether.controlplane.project.entity.Project;
import com.aether.controlplane.project.mapper.dto.ApiKeyDtoMapper;
import com.aether.controlplane.project.mapper.entity.ApiKeyEntityMapper;
import com.aether.controlplane.project.repository.ApiKeyRepository;
import com.aether.controlplane.project.service.ApiKeyService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ApiKeyServiceImpl implements ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;
    private final OrganizationRepository organizationRepository;
    private final ProjectFinder projectFinder;
    private final ApiKeyGenerator apiKeyGenerator;
    private final ApiKeyDtoMapper apiKeyDtoMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('apikey:manage')")
    @Transactional
    public CreatedApiKeyResponse createApiKey(CreateApiKeyRequest request) {
        Organization organization = organizationRepository.getReferenceById(TenantContext.requireTenantId());
        Project project = findModifiableProject(request.projectId());
        GeneratedApiKeyDTO generatedKey = apiKeyGenerator.generate();

        ApiKey apiKey = apiKeyRepository.save(
            ApiKeyEntityMapper.toEntity(organization, project, request, generatedKey));

        publishAuditEvent(AuditAction.API_KEY_CREATED, apiKey);
        return new CreatedApiKeyResponse(generatedKey.rawKey(), apiKeyDtoMapper.toResponse(apiKey));
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('apikey:manage')")
    @Transactional(readOnly = true)
    public PageResponse<ApiKeyResponse> listApiKeys(int pageNumber, int pageSize) {
        return PageResponse.from(apiKeyRepository
            .findByOrganizationIdOrderByCreatedAtDescIdDesc(
                TenantContext.requireTenantId(), PageRequest.of(pageNumber, pageSize))
            .map(apiKeyDtoMapper::toResponse));
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('apikey:manage')")
    @Transactional
    public void revokeApiKey(UUID apiKeyId) {
        ApiKey apiKey = apiKeyRepository
            .findByIdAndOrganizationId(apiKeyId, TenantContext.requireTenantId())
            .orElseThrow(() -> new ResourceNotFoundException("API key"));
        if (apiKey.revoke(Instant.now())) {
            publishAuditEvent(AuditAction.API_KEY_REVOKED, apiKey);
        }
    }

    private Project findModifiableProject(UUID projectId) {
        if (projectId == null) {
            return null;
        }
        Project project = projectFinder.getById(projectId);
        project.ensureModifiable();
        return project;
    }

    private void publishAuditEvent(AuditAction action, ApiKey apiKey) {
        eventPublisher.publishEvent(new AuditEvent(action, apiKey.getId(), Map.of(
            "name", apiKey.getName(),
            "keyPrefix", apiKey.getKeyPrefix(),
            "scopes", apiKey.getScopes())));
    }
}
