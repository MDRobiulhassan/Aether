package com.aether.controlplane.identity.service;

import com.aether.controlplane.common.security.CustomUserDetails;
import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.request.avatar.AvatarUploadRequest;
import com.aether.controlplane.identity.dto.request.passwordchange.ChangePasswordRequest;
import com.aether.controlplane.identity.dto.request.profile.UpdateProfileRequest;
import com.aether.controlplane.identity.dto.response.AvatarUploadResponse;
import com.aether.controlplane.identity.dto.response.UserResponse;

import java.util.UUID;

public interface UserService {
    CustomUserDetails loadUserById(UUID userId);

    UserResponse getProfile(UUID userId);

    UserResponse updateProfile(UUID userId, UpdateProfileRequest request);

    AvatarUploadResponse createAvatarUpload(UUID userId, AvatarUploadRequest request);

    UserResponse confirmAvatar(UUID userId, String key);

    AuthTokensDTO changePassword(UUID userId, ChangePasswordRequest request);
}
