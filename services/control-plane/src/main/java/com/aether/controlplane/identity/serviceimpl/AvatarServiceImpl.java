package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.common.exception.ApiException;
import com.aether.controlplane.common.exception.ErrorCode;
import com.aether.controlplane.common.storage.ObjectStoragePort;
import com.aether.controlplane.identity.component.AvatarUrlResolver;
import com.aether.controlplane.identity.component.UserFinder;
import com.aether.controlplane.identity.dto.request.avatar.AvatarUploadRequest;
import com.aether.controlplane.identity.dto.response.AvatarUploadResponse;
import com.aether.controlplane.identity.dto.response.UserResponse;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.mapper.dto.UserDtoMapper;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.service.AvatarService;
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
    private final ObjectStoragePort storage;

    @Override
    public AvatarUploadResponse createUpload(UUID userId, AvatarUploadRequest request) {
        String key = prefix(userId) + UUID.randomUUID();
        URI uploadUrl = storage.presignUpload(key, request.contentType(), request.size());
        return new AvatarUploadResponse(uploadUrl, key);
    }

    @Override
    public UserResponse confirmUpload(UUID userId, String key) {
        validateKey(userId, key);
        User user = userFinder.getById(userId);
        String previous = user.getAvatarUrl();
        user.setAvatarUrl(key);
        User saved = userRepository.save(user);
        deleteReplaced(previous, key);
        return userDtoMapper.toResponse(saved);
    }

    private void deleteReplaced(String previous, String current) {
        boolean uploaded = previous != null && previous.startsWith(AvatarUrlResolver.KEY_PREFIX);
        if (uploaded && !previous.equals(current)) {
            storage.deleteObject(previous);
        }
    }

    private void validateKey(UUID userId, String key) {
        if (!key.startsWith(prefix(userId))) {
            throw invalidKey("Invalid avatar key.");
        }
        if (!storage.existsObject(key)) {
            throw invalidKey("Upload not found.");
        }
    }

    private String prefix(UUID userId) {
        return AvatarUrlResolver.KEY_PREFIX + userId + "/";
    }

    private ApiException invalidKey(String detail) {
        return new ApiException(ErrorCode.VALIDATION_FAILED, detail).with("field", "key");
    }
}
