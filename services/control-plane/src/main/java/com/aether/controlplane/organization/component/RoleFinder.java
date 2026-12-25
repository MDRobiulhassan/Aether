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

    private final RoleRepository roles;

    public Role get(OrganizationRole role) {
        return roles.findByScopeAndName(RoleScope.ORGANIZATION, role.name())
            .orElseThrow(() -> new ResourceNotFoundException("Role"));
    }
}
