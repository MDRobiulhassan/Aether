package com.aether.controlplane.identity.controller;

import com.aether.controlplane.common.security.CustomUserDetails;
import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.request.avatar.AvatarConfirmRequest;
import com.aether.controlplane.identity.dto.request.avatar.AvatarUploadRequest;
import com.aether.controlplane.identity.dto.request.passwordchange.ChangePasswordRequest;
import com.aether.controlplane.identity.dto.request.profile.UpdateProfileRequest;
import com.aether.controlplane.identity.ratelimit.AuthRateLimiter;
import com.aether.controlplane.identity.security.AuthenticationCookieWriter;
import com.aether.controlplane.identity.service.UserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthenticationCookieWriter cookieWriter;
    private final AuthRateLimiter rateLimiter;

    @GetMapping
    public ResponseEntity<?> getMe(@AuthenticationPrincipal CustomUserDetails principal) {
        return ResponseEntity.ok(userService.getProfile(principal.getId()));
    }

    @PutMapping
    public ResponseEntity<?> updateMe(@AuthenticationPrincipal CustomUserDetails principal,
                                                 @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(principal.getId(), request));
    }

    @PostMapping("/avatar/upload-url")
    public ResponseEntity<?> createAvatarUpload(
        @AuthenticationPrincipal CustomUserDetails principal,
        @Valid @RequestBody AvatarUploadRequest request) {
        return ResponseEntity.ok(userService.createAvatarUpload(principal.getId(), request));
    }

    @PutMapping("/avatar")
    public ResponseEntity<?> confirmAvatar(@AuthenticationPrincipal CustomUserDetails principal,
                                                      @Valid @RequestBody AvatarConfirmRequest request) {
        return ResponseEntity.ok(userService.confirmAvatar(principal.getId(), request.key()));
    }

    @PutMapping("/password")
    public ResponseEntity<?> changePassword(@AuthenticationPrincipal CustomUserDetails principal,
                                               @Valid @RequestBody ChangePasswordRequest request,
                                               HttpServletResponse response) {
        rateLimiter.passwordChange(principal.getId());
        AuthTokensDTO tokens = userService.changePassword(principal.getId(), request);
        cookieWriter.addAuthCookies(response, tokens.accessToken(), tokens.refreshToken());
        return ResponseEntity.noContent().build();
    }
}
