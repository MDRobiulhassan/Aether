package com.aether.controlplane.organization.serviceimpl;

import com.aether.controlplane.common.exception.ConflictException;
import com.aether.controlplane.common.tenant.TenantScope;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.user.UserFinder;
import com.aether.controlplane.organization.component.MembershipFinder;
import com.aether.controlplane.organization.component.RoleFinder;
import com.aether.controlplane.organization.dto.request.CreateOrganizationRequest;
import com.aether.controlplane.organization.dto.request.UpdateOrganizationRequest;
import com.aether.controlplane.organization.dto.response.OrganizationResponse;
import com.aether.controlplane.organization.entity.Organization;
import com.aether.controlplane.organization.entity.OrganizationMember;
import com.aether.controlplane.organization.entity.Role;
import com.aether.controlplane.organization.enums.OrganizationRole;
import com.aether.controlplane.organization.mapper.dto.OrganizationDtoMapper;
import com.aether.controlplane.organization.mapper.entity.OrganizationEntityMapper;
import com.aether.controlplane.organization.mapper.entity.OrganizationMemberEntityMapper;
import com.aether.controlplane.organization.repository.OrganizationMemberRepository;
import com.aether.controlplane.organization.repository.OrganizationRepository;
import com.aether.controlplane.organization.service.OrganizationService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrganizationServiceImpl implements OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final MembershipFinder membershipFinder;
    private final RoleFinder roleFinder;
    private final UserFinder userFinder;
    private final TenantScope tenantScope;
    private final OrganizationDtoMapper organizationMapper;

    @Override
    @Transactional
    public OrganizationResponse createOrganization(UUID userId, CreateOrganizationRequest request) {
        Organization organization = saveOrganization(request);
        tenantScope.enter(organization.getId(), userId);
        OrganizationMember ownerMembership = createOwnerMembership(organization, userId);
        return organizationMapper.toResponse(organizationMemberRepository.save(ownerMembership));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrganizationResponse> listMyOrganizations(UUID userId) {
        return organizationMemberRepository.findAllOfUser(userId)
            .stream()
            .map(organizationMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrganizationResponse getCurrentOrganization(UUID userId) {
        return organizationMapper.toResponse(membershipFinder.ofUser(userId));
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('organization:update')")
    @Transactional
    public OrganizationResponse updateCurrentOrganization(UUID userId, UpdateOrganizationRequest request) {
        OrganizationMember organizationMembership = membershipFinder.ofUser(userId);
        Organization organization = organizationMembership.getOrganization();
        organization.setName(request.name().trim());
        organization.setDescription(request.description());
        return organizationMapper.toResponse(organizationMembership);
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('organization:delete')")
    @Transactional
    public void deleteCurrentOrganization(UUID userId) {
        membershipFinder.ofUser(userId)
            .getOrganization()
            .softDelete(userId);
    }

    private Organization saveOrganization(CreateOrganizationRequest request) {
        try {
            Organization organization = OrganizationEntityMapper.toEntity(request);
            return organizationRepository.saveAndFlush(organization);
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("This slug is already taken.");
        }
    }

    private OrganizationMember createOwnerMembership(Organization organization, UUID userId) {
        User user = userFinder.getById(userId);
        Role ownerRole = roleFinder.get(OrganizationRole.OWNER);
        return OrganizationMemberEntityMapper.toEntity(organization, user, ownerRole);
    }
}
