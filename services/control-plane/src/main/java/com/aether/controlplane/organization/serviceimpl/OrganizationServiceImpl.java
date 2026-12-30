package com.aether.controlplane.organization.serviceimpl;

import com.aether.controlplane.audit.enums.AuditAction;
import com.aether.controlplane.audit.event.AuditEvent;
import com.aether.controlplane.common.exception.ConflictException;
import com.aether.controlplane.common.tenant.TenantScope;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.user.UserFinder;
import com.aether.controlplane.organization.component.MembershipFinder;
import com.aether.controlplane.organization.component.RoleFinder;
import com.aether.controlplane.organization.dto.request.organization.CreateOrganizationRequest;
import com.aether.controlplane.organization.dto.request.organization.UpdateOrganizationRequest;
import com.aether.controlplane.organization.dto.response.organization.OrganizationResponse;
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
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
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
    private final OrganizationDtoMapper organizationDtoMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public OrganizationResponse createOrganization(UUID userId, CreateOrganizationRequest request) {
        Organization organization = saveOrganization(request);
        tenantScope.enter(organization.getId(), userId);
        OrganizationMember ownerMembership =
            organizationMemberRepository.save(createOwnerMembership(organization, userId));
        eventPublisher.publishEvent(new AuditEvent(AuditAction.ORGANIZATION_CREATED, organization.getId(),
            Map.of("name", organization.getName())));
        return organizationDtoMapper.toResponse(ownerMembership);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrganizationResponse> listMyOrganizations(UUID userId) {
        return organizationMemberRepository.findAllOfUser(userId)
            .stream()
            .map(organizationDtoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public OrganizationResponse getCurrentOrganization(UUID userId) {
        return organizationDtoMapper.toResponse(membershipFinder.findByUserId(userId));
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('organization:update')")
    @Transactional
    public OrganizationResponse updateCurrentOrganization(UUID userId, UpdateOrganizationRequest request) {
        OrganizationMember membership = membershipFinder.findByUserId(userId);
        Organization organization = membership.getOrganization();
        organization.setName(request.name().trim());
        organization.setDescription(request.description());
        eventPublisher.publishEvent(new AuditEvent(AuditAction.ORGANIZATION_UPDATED, organization.getId(),
            Map.of("name", organization.getName())));
        return organizationDtoMapper.toResponse(membership);
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('organization:delete')")
    @Transactional
    public void deleteCurrentOrganization(UUID userId) {
        Organization organization = membershipFinder.findByUserId(userId).getOrganization();
        organization.softDelete(userId);
        eventPublisher.publishEvent(new AuditEvent(AuditAction.ORGANIZATION_DELETED, organization.getId(),
            Map.of("name", organization.getName())));
    }

    private Organization saveOrganization(CreateOrganizationRequest request) {
        try {
            return organizationRepository.saveAndFlush(OrganizationEntityMapper.toEntity(request));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("This slug is already taken.");
        }
    }

    private OrganizationMember createOwnerMembership(Organization organization, UUID userId) {
        User user = userFinder.getById(userId);
        Role ownerRole = roleFinder.findOrganizationRole(OrganizationRole.OWNER);
        return OrganizationMemberEntityMapper.toEntity(organization, user, ownerRole);
    }
}
