package com.aether.controlplane.organization.controller;

import com.aether.controlplane.common.security.AuthenticatedUser;
import com.aether.controlplane.organization.dto.request.organization.ChangeRoleRequest;
import com.aether.controlplane.organization.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/organizations/current/members")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    @GetMapping
    public ResponseEntity<?> listMembers() {
        return ResponseEntity.ok(memberService.listMembers());
    }

    @PutMapping("/{memberId}/role")
    public ResponseEntity<?> changeMemberRole(@AuthenticationPrincipal AuthenticatedUser user,
                                              @PathVariable UUID memberId,
                                              @Valid @RequestBody ChangeRoleRequest request) {
        return ResponseEntity.ok(memberService.changeMemberRole(user.id(), memberId, request));
    }

    @DeleteMapping("/{memberId}")
    public ResponseEntity<?> removeMember(@AuthenticationPrincipal AuthenticatedUser user,
                                          @PathVariable UUID memberId) {
        memberService.removeMember(user.id(), memberId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/me")
    public ResponseEntity<?> leaveOrganization(@AuthenticationPrincipal AuthenticatedUser user) {
        memberService.leaveOrganization(user.id());
        return ResponseEntity.noContent().build();
    }
}
