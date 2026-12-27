package com.aether.controlplane.organization.component;

import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.organization.entity.Role;
import com.aether.controlplane.organization.enums.OrganizationRole;
import com.aether.controlplane.organization.enums.RoleScope;
import com.aether.controlplane.organization.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoleFinder {

    private final RoleRepository roleRepository;

    public Role findOrganizationRole(OrganizationRole organizationRole) {
        return roleRepository.findByScopeAndName(RoleScope.ORGANIZATION, organizationRole.name())
            .orElseThrow(() -> new ResourceNotFoundException("Role"));
    }
}
