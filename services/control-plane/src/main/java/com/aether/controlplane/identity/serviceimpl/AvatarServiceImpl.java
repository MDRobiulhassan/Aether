package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.common.exception.ApiException;
import com.aether.controlplane.common.exception.ErrorCode;
import com.aether.controlplane.common.storage.ObjectStoragePort;
import com.aether.controlplane.identity.dto.request.avatar.AvatarUploadRequest;
import com.aether.controlplane.identity.dto.response.AvatarUploadResponse;
import com.aether.controlplane.identity.dto.response.UserResponse;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.mapper.dto.UserDtoMapper;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.service.AvatarService;
import com.aether.controlplane.identity.user.AvatarUrlResolver;
import com.aether.controlplane.identity.user.UserFinder;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AvatarServiceImpl implements AvatarService {

    private final UserRepository userRepository;
    private final UserFinder userFinder;
    private final UserDtoMapper userDtoMapper;
    private final ObjectStoragePort objectStoragePort;

    @Override
    public AvatarUploadResponse createUpload(UUID userId, AvatarUploadRequest request) {
        String avatarKey = buildKeyPrefix(userId) + UUID.randomUUID();
        URI uploadUrl = objectStoragePort.presignUpload(avatarKey, request.contentType(), request.size());
        return new AvatarUploadResponse(uploadUrl, avatarKey);
    }

    @Override
    public UserResponse confirmUpload(UUID userId, String key) {
        validateKey(userId, key);
        User user = userFinder.getById(userId);
        String previousKey = user.getAvatarUrl();
        user.setAvatarUrl(key);
        User savedUser = userRepository.save(user);
        deleteReplacedAvatar(previousKey, key);
        return userDtoMapper.toResponse(savedUser);
    }

    private void deleteReplacedAvatar(String previousKey, String currentKey) {
        boolean isUploadedObject = previousKey != null && previousKey.startsWith(AvatarUrlResolver.KEY_PREFIX);
        if (isUploadedObject && !previousKey.equals(currentKey)) {
            objectStoragePort.deleteObject(previousKey);
        }
    }

    private void validateKey(UUID userId, String key) {
        if (!key.startsWith(buildKeyPrefix(userId))) {
            throw invalidKeyException("Invalid avatar key.");
        }
        if (!objectStoragePort.existsObject(key)) {
            throw invalidKeyException("Upload not found.");
        }
    }

    private String buildKeyPrefix(UUID userId) {
        return AvatarUrlResolver.KEY_PREFIX + userId + "/";
    }

    private ApiException invalidKeyException(String detail) {
        return new ApiException(ErrorCode.VALIDATION_FAILED, detail).withExtension("field", "key");
    }
}
