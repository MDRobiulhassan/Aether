package com.aether.controlplane.identity.component;

import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class UserFinder {

    private final UserRepository userRepository;

    public User getById(UUID id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User"));
    }
}
