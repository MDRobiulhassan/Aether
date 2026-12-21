package com.aether.controlplane.identity.mapper.entity;

import com.aether.controlplane.identity.entity.OneTimeCode;
import com.aether.controlplane.identity.entity.User;
import com.aether.controlplane.identity.enums.OtpPurpose;
import lombok.experimental.UtilityClass;

import java.time.Instant;

@UtilityClass
public class OneTimeCodeMapper {

    public static OneTimeCode toEntity(
        User user,
        OtpPurpose purpose,
        String codeHash,
        Instant expiresAt
    ) {
        OneTimeCode code = new OneTimeCode();
        code.setUser(user);
        code.setPurpose(purpose);
        code.setCodeHash(codeHash);
        code.setExpiresAt(expiresAt);
        return code;
    }
}
