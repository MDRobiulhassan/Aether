package com.aether.controlplane.identity.service;

import com.aether.controlplane.identity.dto.request.UpdateProfileRequest;
import com.aether.controlplane.identity.dto.response.UserResponse;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.UUID;

public interface UserService {
    UserDetails loadUserById(UUID userId);

    UserResponse getProfile(UUID userId);

    UserResponse updateProfile(UUID userId, UpdateProfileRequest request);
}
