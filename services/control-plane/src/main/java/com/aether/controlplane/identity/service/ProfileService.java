package com.aether.controlplane.identity.service;

import com.aether.controlplane.identity.dto.request.UpdateProfileRequest;
import com.aether.controlplane.identity.dto.response.UserResponse;

import java.util.UUID;

public interface ProfileService {

    UserResponse getProfile(UUID userId);

    UserResponse updateProfile(UUID userId, UpdateProfileRequest request);
}
