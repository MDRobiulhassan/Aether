package com.aether.controlplane.common.storage;

import java.net.URI;

public interface ObjectStoragePort {
    URI presignUpload(String key, String contentType, long size);

    boolean existsObject(String key);

    URI presignDownload(String key);

    void deleteObject(String key);
}
