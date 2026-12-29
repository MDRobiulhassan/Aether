package com.aether.controlplane.organization.dto.response.organization;

import java.util.UUID;

public record OrganizationResponse(UUID id, String name, String slug, String description, String role) {
}
