package com.aether.controlplane.organization.controller;

import com.aether.controlplane.common.security.AuthenticatedUser;
import com.aether.controlplane.organization.dto.request.invite.AcceptInvitationRequest;
import com.aether.controlplane.organization.dto.request.invite.InviteMemberRequest;
import com.aether.controlplane.organization.service.InvitationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class InvitationController {

    private final InvitationService invitationService;

    @PostMapping("/organizations/current/invitations")
    public ResponseEntity<?> inviteMember(@AuthenticationPrincipal AuthenticatedUser user,
                                          @Valid @RequestBody InviteMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(invitationService.inviteMember(user.id(), request));
    }

    @GetMapping("/organizations/current/invitations")
    public ResponseEntity<?> listPendingInvitations() {
        return ResponseEntity.ok(invitationService.listPendingInvitations());
    }

    @DeleteMapping("/organizations/current/invitations/{invitationId}")
    public ResponseEntity<?> revokeInvitation(@AuthenticationPrincipal AuthenticatedUser user,
                                              @PathVariable UUID invitationId) {
        invitationService.revokeInvitation(user.id(), invitationId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/invitations/accept")
    public ResponseEntity<?> acceptInvitation(@AuthenticationPrincipal AuthenticatedUser user,
                                              @Valid @RequestBody AcceptInvitationRequest request) {
        return ResponseEntity.ok(invitationService.acceptInvitation(user.id(), request));
    }
}
