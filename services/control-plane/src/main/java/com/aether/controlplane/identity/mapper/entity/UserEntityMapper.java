package com.aether.controlplane.identity.mapper.entity;

import com.aether.controlplane.identity.dto.internal.OAuthProfileDTO;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.UserStatus;
import lombok.experimental.UtilityClass;

import java.time.Instant;

@UtilityClass
public class UserEntityMapper {

    public static User toNewOAuthUser(OAuthProfileDTO profile, String email, Instant now) {
        User user = new User();
        user.setEmail(email);
        user.setName(profile.name() != null && !profile.name().isBlank() ? profile.name() : email.substring(0, email.indexOf('@')));
        user.setAvatarUrl(profile.avatarUrl());
        user.setStatus(UserStatus.ACTIVE);
        user.setEmailVerifiedAt(now);
        return user;
    }

    public static User toNewLocalUser(String name, String email, String passwordHash) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordHash);
        user.setStatus(UserStatus.ACTIVE);
        return user;
    }
}
