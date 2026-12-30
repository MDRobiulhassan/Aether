package com.aether.controlplane.organization.service;

import com.aether.controlplane.organization.dto.request.invite.AcceptInvitationRequest;
import com.aether.controlplane.organization.dto.request.invite.InviteMemberRequest;
import com.aether.controlplane.organization.dto.response.invite.InvitationResponse;
import com.aether.controlplane.organization.dto.response.organization.OrganizationResponse;

import java.util.List;
import java.util.UUID;

public interface InvitationService {
    InvitationResponse inviteMember(UUID actorUserId, InviteMemberRequest request);

    List<InvitationResponse> listPendingInvitations();

    void revokeInvitation(UUID actorUserId, UUID invitationId);

    OrganizationResponse acceptInvitation(UUID userId, AcceptInvitationRequest request);
}
