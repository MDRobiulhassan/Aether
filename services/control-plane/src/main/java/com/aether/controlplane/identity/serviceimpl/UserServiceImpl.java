package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.identity.component.UserFinder;
import com.aether.controlplane.identity.dto.request.profile.UpdateProfileRequest;
import com.aether.controlplane.identity.dto.response.UserResponse;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.mapper.dto.UserDtoMapper;
import com.aether.controlplane.identity.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserFinder userFinder;
    private final UserDtoMapper userDtoMapper;

    @Override
    @Transactional(readOnly = true)
    public UserResponse getProfile(UUID userId) {
        return userDtoMapper.toResponse(userFinder.getById(userId));
    }

    @Override
    @Transactional
    public UserResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = userFinder.getById(userId);
        user.setName(request.name().trim());
        return userDtoMapper.toResponse(user);
    }
}
