package com.aether.controlplane.identity.controller;

import com.aether.controlplane.common.security.AuthenticatedUser;
import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.request.avatar.AvatarConfirmRequest;
import com.aether.controlplane.identity.dto.request.avatar.AvatarUploadRequest;
import com.aether.controlplane.identity.dto.request.passwordchange.ChangePasswordRequest;
import com.aether.controlplane.identity.dto.request.profile.UpdateProfileRequest;
import com.aether.controlplane.identity.ratelimit.AuthRateLimiter;
import com.aether.controlplane.identity.security.AuthenticationCookieWriter;
import com.aether.controlplane.identity.service.AvatarService;
import com.aether.controlplane.identity.service.PasswordService;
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
    private final AvatarService avatarService;
    private final PasswordService passwordService;
    private final AuthenticationCookieWriter authenticationCookieWriter;
    private final AuthRateLimiter authRateLimiter;

    @GetMapping
    public ResponseEntity<?> getCurrentUserProfile(@AuthenticationPrincipal AuthenticatedUser user) {
        return ResponseEntity.ok(userService.getProfile(user.id()));
    }

    @PutMapping
    public ResponseEntity<?> updateCurrentUserProfile(@AuthenticationPrincipal AuthenticatedUser user,
                                                      @Valid @RequestBody UpdateProfileRequest request) {
        return ResponseEntity.ok(userService.updateProfile(user.id(), request));
    }

    @PostMapping("/avatar/upload-url")
    public ResponseEntity<?> createAvatarUpload(@AuthenticationPrincipal AuthenticatedUser user,
                                                @Valid @RequestBody AvatarUploadRequest request) {
        return ResponseEntity.ok(avatarService.createUpload(user.id(), request));
    }

    @PutMapping("/avatar")
    public ResponseEntity<?> confirmAvatar(@AuthenticationPrincipal AuthenticatedUser user,
                                           @Valid @RequestBody AvatarConfirmRequest request) {
        return ResponseEntity.ok(avatarService.confirmUpload(user.id(), request.key()));
    }

    @PutMapping("/password")
    public ResponseEntity<?> changePassword(@AuthenticationPrincipal AuthenticatedUser user,
                                            @Valid @RequestBody ChangePasswordRequest request,
                                            HttpServletResponse response) {
        authRateLimiter.enforcePasswordChangeLimit(user.id());
        AuthTokensDTO tokens = passwordService.changePassword(user.id(), request);
        authenticationCookieWriter.addAuthCookies(response, tokens.accessToken(), tokens.refreshToken());
        return ResponseEntity.noContent().build();
    }
}
