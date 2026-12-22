package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.common.exception.ApiException;
import com.aether.controlplane.common.exception.ErrorCode;
import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.common.security.CustomUserDetails;
import com.aether.controlplane.common.storage.ObjectStoragePort;
import com.aether.controlplane.identity.component.AuthTokenIssuer;
import com.aether.controlplane.identity.component.PasswordHasher;
import com.aether.controlplane.identity.component.RefreshTokenManager;
import com.aether.controlplane.identity.dto.internal.AuthTokensDTO;
import com.aether.controlplane.identity.dto.request.avatar.AvatarUploadRequest;
import com.aether.controlplane.identity.dto.request.passwordchange.ChangePasswordRequest;
import com.aether.controlplane.identity.dto.request.profile.UpdateProfileRequest;
import com.aether.controlplane.identity.dto.response.AvatarUploadResponse;
import com.aether.controlplane.identity.dto.response.UserResponse;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.UserStatus;
import com.aether.controlplane.identity.mapper.dto.UserDtoMapper;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserDtoMapper userDtoMapper;
    private final ObjectStoragePort storage;
    private final PasswordHasher passwordHasher;
    private final RefreshTokenManager refreshTokenManager;
    private final AuthTokenIssuer tokenIssuer;

    @Override
    public CustomUserDetails loadUserById(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return toUserDetails(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getProfile(UUID userId) {
        return userDtoMapper.toResponse(findUser(userId));
    }

    @Override
    @Transactional
    public UserResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = findUser(userId);
        user.setName(request.name().trim());
        return userDtoMapper.toResponse(user);
    }

    @Override
    public AvatarUploadResponse createAvatarUpload(UUID userId, AvatarUploadRequest request) {
        String key = avatarPrefix(userId) + UUID.randomUUID();
        URI uploadUrl = storage.presignUpload(key, request.contentType(), request.size());
        return new AvatarUploadResponse(uploadUrl, key);
    }

    @Override
    public UserResponse confirmAvatar(UUID userId, String key) {
        validateAvatarKey(userId, key);
        User user = findUser(userId);
        user.setAvatarUrl(key);
        return userDtoMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public AuthTokensDTO changePassword(UUID userId, ChangePasswordRequest request) {
        User user = findUser(userId);
        validateCurrentPassword(request, user);
        user.setPasswordHash(passwordHasher.hashConfirmed(request.newPassword(), request.confirmPassword()));
        refreshTokenManager.revokeAllForUser(userId);
        return tokenIssuer.issueFor(userId);
    }

    private String avatarPrefix(UUID userId) {
        return "avatars/" + userId + "/";
    }

    private ApiException invalid(String field, String detail) {
        return new ApiException(ErrorCode.VALIDATION_FAILED, detail).with("field", field);
    }

    private CustomUserDetails toUserDetails(User user) {
        return new CustomUserDetails(
            user.getId(),
            user.getEmail(),
            user.getPasswordHash(),
            List.of(),
            user.getStatus() == UserStatus.ACTIVE,
            user.getTokensValidAfter()
        );
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User"));
    }

    private void validateAvatarKey(UUID userId, String key) {
        if (!key.startsWith(avatarPrefix(userId))) {
            throw invalid("key", "Invalid avatar key.");
        }
        if (!storage.exists(key)) {
            throw invalid("key", "Upload not found.");
        }
    }

    private void validateCurrentPassword(ChangePasswordRequest request, User user) {
        if (user.getPasswordHash() == null) {
            throw invalid("currentPassword", "No password is set. Use \"Forgot password\" to create one.");
        }
        if (!passwordHasher.matches(request.currentPassword(), user.getPasswordHash())) {
            throw invalid("currentPassword", "Current password is incorrect.");
        }
    }
}
