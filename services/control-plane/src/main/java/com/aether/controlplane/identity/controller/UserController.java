package com.aether.controlplane.identity.controller;

import com.aether.controlplane.common.security.CustomUserDetails;
import com.aether.controlplane.identity.dto.request.UpdateProfileRequest;
import com.aether.controlplane.identity.service.ProfileService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
public class UserController {

    private final ProfileService profileService;

    @GetMapping
    public ResponseEntity<?> getMe(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(profileService.getProfile(principal.getId()));
    }

    @PutMapping
    public ResponseEntity<?> updateMe(@AuthenticationPrincipal CustomUserDetails principal,
                                      @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(profileService.updateProfile(principal.getId(), request));
    }
}
