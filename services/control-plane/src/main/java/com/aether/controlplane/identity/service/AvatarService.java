package com.aether.controlplane.identity.service;

import com.aether.controlplane.identity.dto.request.avatar.AvatarUploadRequest;
import com.aether.controlplane.identity.dto.response.AvatarUploadResponse;
import com.aether.controlplane.identity.dto.response.UserResponse;

import java.util.UUID;

public interface AvatarService {
    AvatarUploadResponse createUpload(UUID userId, AvatarUploadRequest request);

    UserResponse confirmUpload(UUID userId, String key);
}
