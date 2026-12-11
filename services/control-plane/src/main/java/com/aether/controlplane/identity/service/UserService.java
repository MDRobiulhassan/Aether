package com.aether.controlplane.identity.service;

import org.springframework.security.core.userdetails.UserDetails;

import java.util.UUID;

public interface UserService {
    UserDetails loadUserById(UUID userId);
}
