package com.aether.controlplane.organization.controller;

import com.aether.controlplane.common.security.AuthenticatedUser;
import com.aether.controlplane.organization.dto.request.organization.CreateOrganizationRequest;
import com.aether.controlplane.organization.dto.request.organization.UpdateOrganizationRequest;
import com.aether.controlplane.organization.service.OrganizationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/organizations")
@RequiredArgsConstructor
public class OrganizationController {

    private final OrganizationService organizationService;

    @PostMapping
    public ResponseEntity<?> createOrganization(@AuthenticationPrincipal AuthenticatedUser user,
                                                @Valid @RequestBody CreateOrganizationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(organizationService.createOrganization(user.id(), request));
    }

    @GetMapping
    public ResponseEntity<?> listMyOrganizations(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(organizationService.listMyOrganizations(user.id()));
    }

    @GetMapping("/current")
    public ResponseEntity<?> getCurrentOrganization(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(organizationService.getCurrentOrganization(user.id()));
    }

    @PutMapping("/current")
    public ResponseEntity<?> updateCurrentOrganization(@AuthenticationPrincipal AuthenticatedUser user,
                                                       @Valid @RequestBody UpdateOrganizationRequest request) {
        return ResponseEntity.ok(organizationService.updateCurrentOrganization(user.id(), request));
    }

    @DeleteMapping("/current")
    public ResponseEntity<?> deleteCurrentOrganization(@AuthenticationPrincipal AuthenticatedUser user) {
        organizationService.deleteCurrentOrganization(user.id());
        return ResponseEntity.noContent().build();
    }
}
