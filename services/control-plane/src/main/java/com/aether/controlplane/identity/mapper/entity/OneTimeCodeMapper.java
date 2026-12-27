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
        OneTimeCode oneTimeCode = new OneTimeCode();
        oneTimeCode.setUser(user);
        oneTimeCode.setPurpose(purpose);
        oneTimeCode.setCodeHash(codeHash);
        oneTimeCode.setExpiresAt(expiresAt);
        return oneTimeCode;
    }
}
