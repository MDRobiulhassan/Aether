package com.aether.controlplane.organization.serviceimpl;

import com.aether.controlplane.audit.enums.AuditAction;
import com.aether.controlplane.audit.event.AuditEvent;
import com.aether.controlplane.common.exception.ConflictException;
import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.common.ratelimit.RateLimitPort;
import com.aether.controlplane.common.ratelimit.RateLimitRule;
import com.aether.controlplane.common.security.TokenHasher;
import com.aether.controlplane.common.tenant.TenantContext;
import com.aether.controlplane.common.tenant.TenantScope;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.exception.AuthException;
import com.aether.controlplane.identity.user.UserFinder;
import com.aether.controlplane.organization.component.MemberRolePolicy;
import com.aether.controlplane.organization.component.MembershipFinder;
import com.aether.controlplane.organization.component.RoleFinder;
import com.aether.controlplane.organization.dto.request.invite.AcceptInvitationRequest;
import com.aether.controlplane.organization.dto.request.invite.InviteMemberRequest;
import com.aether.controlplane.organization.dto.response.invite.InvitationResponse;
import com.aether.controlplane.organization.dto.response.organization.OrganizationResponse;
import com.aether.controlplane.organization.entity.Organization;
import com.aether.controlplane.organization.entity.OrganizationInvitation;
import com.aether.controlplane.organization.entity.OrganizationMember;
import com.aether.controlplane.organization.entity.Role;
import com.aether.controlplane.organization.event.InvitationCreatedEvent;
import com.aether.controlplane.organization.mapper.dto.InvitationDtoMapper;
import com.aether.controlplane.organization.mapper.dto.OrganizationDtoMapper;
import com.aether.controlplane.organization.mapper.entity.OrganizationInvitationEntityMapper;
import com.aether.controlplane.organization.mapper.entity.OrganizationMemberEntityMapper;
import com.aether.controlplane.organization.repository.OrganizationInvitationRepository;
import com.aether.controlplane.organization.repository.OrganizationMemberRepository;
import com.aether.controlplane.organization.service.InvitationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InvitationServiceImpl implements InvitationService {

    private static final Duration INVITATION_TIME_TO_LIVE = Duration.ofDays(7);

    private static final RateLimitRule INVITATION_RATE_LIMIT =
        new RateLimitRule("invitation-organization", 20, Duration.ofHours(1));

    private final OrganizationInvitationRepository organizationInvitationRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final MembershipFinder membershipFinder;
    private final MemberRolePolicy memberRolePolicy;
    private final RoleFinder roleFinder;
    private final UserFinder userFinder;
    private final TenantScope tenantScope;
    private final RateLimitPort rateLimitPort;
    private final ApplicationEventPublisher eventPublisher;
    private final InvitationDtoMapper invitationDtoMapper;
    private final OrganizationDtoMapper organizationDtoMapper;

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('member:manage')")
    @Transactional
    public InvitationResponse inviteMember(UUID actorUserId, InviteMemberRequest request) {
        OrganizationMember requestingMember = membershipFinder.findByUserId(actorUserId);
        Organization organization = requestingMember.getOrganization();
        String normalizedEmail = User.normalizeEmail(request.email());
        Role invitedRole = roleFinder.findOrganizationRole(request.role());

        validateInvitation(requestingMember, organization.getId(), normalizedEmail, invitedRole);
        enforceInvitationRateLimit(organization);
        organizationInvitationRepository.deletePending(organization.getId(), normalizedEmail);

        String rawToken = TokenHasher.newOpaqueToken();
        OrganizationInvitation invitation = createInvitation(organization, normalizedEmail, invitedRole, rawToken);

        publishInvitationAuditEvent(AuditAction.INVITATION_SENT, invitation);
        publishInvitationCreatedEvent(organization, normalizedEmail, rawToken);
        return invitationDtoMapper.toResponse(invitation);
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('member:manage')")
    @Transactional(readOnly = true)
    public List<InvitationResponse> listPendingInvitations() {
        UUID organizationId = TenantContext.requireTenantId();
        return organizationInvitationRepository.findPending(organizationId, Instant.now())
            .stream()
            .map(invitationDtoMapper::toResponse)
            .toList();
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('member:manage')")
    @Transactional
    public void revokeInvitation(UUID actorUserId, UUID invitationId) {
        OrganizationMember requestingMember = membershipFinder.findByUserId(actorUserId);
        OrganizationInvitation invitation = organizationInvitationRepository
            .findByIdAndOrganizationIdAndAcceptedAtIsNull(invitationId, TenantContext.requireTenantId())
            .orElseThrow(() -> new ResourceNotFoundException("Invitation"));
        memberRolePolicy.requireCanGrant(requestingMember, invitation.getRole());
        organizationInvitationRepository.delete(invitation);
        publishInvitationAuditEvent(AuditAction.INVITATION_REVOKED, invitation);
    }

    @Override
    @Transactional
    public OrganizationResponse acceptInvitation(UUID userId, AcceptInvitationRequest request) {
        String tokenHash = TokenHasher.sha256Hex(request.token());
        enterInvitationOrganization(tokenHash, userId);

        User invitee = userFinder.getById(userId);
        Instant acceptedAt = Instant.now();

        OrganizationInvitation invitation = findUsableInvitation(tokenHash, invitee, acceptedAt);
        invitation.setAcceptedAt(acceptedAt);
        OrganizationMember membership = createMembership(invitation, invitee);

        publishInvitationAuditEvent(AuditAction.INVITATION_ACCEPTED, invitation);

        return organizationDtoMapper.toResponse(membership);
    }

    private void enforceInvitationRateLimit(Organization organization) {
        rateLimitPort.enforceLimit(INVITATION_RATE_LIMIT, organization.getId().toString());
    }

    private OrganizationInvitation createInvitation(Organization organization, String normalizedEmail,
                                                    Role invitedRole, String rawToken) {
        OrganizationInvitation invitation = OrganizationInvitationEntityMapper.toEntity(
            organization,
            normalizedEmail,
            invitedRole,
            TokenHasher.sha256Hex(rawToken),
            Instant.now().plus(INVITATION_TIME_TO_LIVE)
        );
        return organizationInvitationRepository.save(invitation);
    }

    private void publishInvitationCreatedEvent(Organization organization, String normalizedEmail, String rawToken) {
        eventPublisher.publishEvent(new InvitationCreatedEvent(
            normalizedEmail, organization.getName(), rawToken, INVITATION_TIME_TO_LIVE));
    }

    private void enterInvitationOrganization(String tokenHash, UUID userId) {
        UUID organizationId = organizationInvitationRepository.findOrganizationIdByTokenHash(tokenHash)
            .orElseThrow(AuthException::oneTimeTokenInvalid);
        tenantScope.enter(organizationId, userId);
    }

    private OrganizationInvitation findUsableInvitation(String tokenHash, User invitee, Instant acceptedAt) {
        return organizationInvitationRepository.findByTokenHashForUpdate(tokenHash)
            .filter(invitation ->
                invitation.isUsable(acceptedAt) && invitation.getEmail().equals(invitee.getEmail()))
            .orElseThrow(AuthException::oneTimeTokenInvalid);
    }

    private OrganizationMember createMembership(OrganizationInvitation invitation, User invitee) {
        OrganizationMember membership = OrganizationMemberEntityMapper.toEntity(
            invitation.getOrganization(), invitee, invitation.getRole());

        return organizationMemberRepository.save(membership);
    }

    private void requireCanReplacePendingInvitation(OrganizationMember requestingMember,
                                                    UUID organizationId, String email) {
        organizationInvitationRepository
            .findByOrganizationIdAndEmailAndAcceptedAtIsNull(organizationId, email)
            .ifPresent(pendingInvitation ->
                memberRolePolicy.requireCanGrant(requestingMember, pendingInvitation.getRole()));
    }

    private void validateInvitation(OrganizationMember requestingMember, UUID organizationId,
                                    String email, Role invitedRole) {
        memberRolePolicy.requireCanGrant(requestingMember, invitedRole);
        requireNotAlreadyMember(organizationId, email);
        requireCanReplacePendingInvitation(requestingMember, organizationId, email);
    }

    private void requireNotAlreadyMember(UUID organizationId, String email) {
        if (organizationMemberRepository.existsByOrganizationIdAndUserEmail(organizationId, email)) {
            throw new ConflictException("This user is already a member.");
        }
    }

    private void publishInvitationAuditEvent(AuditAction action, OrganizationInvitation invitation) {
        eventPublisher.publishEvent(new AuditEvent(action, invitation.getId(),
            Map.of("email", invitation.getEmail(), "role", invitation.getRole().getName())));
    }
}
