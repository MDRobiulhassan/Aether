package com.aether.controlplane.organization.service;

import com.aether.controlplane.organization.dto.request.ChangeRoleRequest;
import com.aether.controlplane.organization.dto.response.MemberResponse;

import java.util.List;
import java.util.UUID;

public interface MemberService {
    List<MemberResponse> listMembers();

    MemberResponse changeMemberRole(UUID actorUserId, UUID memberId, ChangeRoleRequest request);

    void removeMember(UUID actorUserId, UUID memberId);

    void leaveOrganization(UUID userId);
}
