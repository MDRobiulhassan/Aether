package com.aether.controlplane.identity.component;

import com.aether.controlplane.common.storage.ObjectStoragePort;
import lombok.RequiredArgsConstructor;
import org.mapstruct.Named;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AvatarUrlResolver {

    public static final String KEY_PREFIX = "avatars/";

    private final ObjectStoragePort storage;

    @Named("avatarUrl")
    public String resolve(String stored) {
        if (stored == null || !stored.startsWith(KEY_PREFIX)) {
            return stored;
        }
        return storage.presignDownload(stored).toString();
    }
}
