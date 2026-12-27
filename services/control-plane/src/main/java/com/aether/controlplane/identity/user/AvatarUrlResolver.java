package com.aether.controlplane.identity.user;

import com.aether.controlplane.common.storage.ObjectStoragePort;
import lombok.RequiredArgsConstructor;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AvatarUrlResolver {

    public static final String KEY_PREFIX = "avatars/";

    private final ObjectStoragePort objectStoragePort;

    @Named("avatarUrl")
    public String resolve(String storedValue) {
        if (storedValue == null || !storedValue.startsWith(KEY_PREFIX)) {
            return storedValue;
        }
        return objectStoragePort.presignDownload(storedValue).toString();
    }
}
