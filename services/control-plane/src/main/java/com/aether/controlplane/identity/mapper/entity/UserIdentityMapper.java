package com.aether.controlplane.identity.mapper.entity;

import com.aether.controlplane.identity.dto.internal.OAuthProfileDTO;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.entity.UserIdentity;
import lombok.experimental.UtilityClass;

import java.time.Instant;

@UtilityClass
public class UserIdentityMapper {

    public static UserIdentity toEntity(User user, OAuthProfileDTO profile, Instant now) {
        UserIdentity identity = new UserIdentity();
        identity.setUser(user);
        identity.setProvider(profile.provider());
        identity.setProviderSubject(profile.subject());
        identity.setProviderEmail(profile.email());
        identity.setLastLoginAt(now);
        return identity;
    }
}
