package com.aether.controlplane.organization.service;

import com.aether.controlplane.organization.dto.request.AcceptInvitationRequest;
import com.aether.controlplane.organization.dto.request.InviteMemberRequest;
import com.aether.controlplane.organization.dto.response.InvitationResponse;
import com.aether.controlplane.organization.dto.response.OrganizationResponse;

import java.util.List;
import java.util.UUID;

public interface InvitationService {
    InvitationResponse inviteMember(UUID actorUserId, InviteMemberRequest request);

    List<InvitationResponse> listPendingInvitations();

    void revokeInvitation(UUID invitationId);

    OrganizationResponse acceptInvitation(UUID userId, AcceptInvitationRequest request);
}
