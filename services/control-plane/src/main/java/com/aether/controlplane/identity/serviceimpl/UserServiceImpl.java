package com.aether.controlplane.identity.serviceimpl;

import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.common.security.CustomUserDetails;
import com.aether.controlplane.identity.dto.request.UpdateProfileRequest;
import com.aether.controlplane.identity.dto.response.UserResponse;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.UserStatus;
import com.aether.controlplane.identity.mapper.dto.UserDtoMapper;
import com.aether.controlplane.identity.repository.UserRepository;
import com.aether.controlplane.identity.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserDtoMapper userDtoMapper;

    @Override
    public UserDetails loadUserById(UUID userId) {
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
        user.setAvatarUrl(request.avatarUrl());
        return userDtoMapper.toResponse(user);
    }

    private UserDetails toUserDetails(User user) {
        return new CustomUserDetails(
            user.getId(),
            user.getEmail(),
            user.getPasswordHash(),
            List.of(),
            user.getStatus() == UserStatus.ACTIVE
        );
    }

    private User findUser(UUID userId) {
        return userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User"));
    }
}
