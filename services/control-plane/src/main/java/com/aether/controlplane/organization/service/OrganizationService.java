package com.aether.controlplane.organization.service;

import com.aether.controlplane.organization.dto.request.organization.CreateOrganizationRequest;
import com.aether.controlplane.organization.dto.request.organization.UpdateOrganizationRequest;
import com.aether.controlplane.organization.dto.response.organization.OrganizationResponse;

import java.util.List;
import java.util.UUID;

public interface OrganizationService {
    OrganizationResponse createOrganization(UUID userId, CreateOrganizationRequest request);

    List<OrganizationResponse> listMyOrganizations(UUID userId);

    OrganizationResponse getCurrentOrganization(UUID userId);

    OrganizationResponse updateCurrentOrganization(UUID userId, UpdateOrganizationRequest request);

    void deleteCurrentOrganization(UUID userId);
}
