package com.aether.controlplane.common.storage;

import java.net.URI;

public interface ObjectStoragePort {
    URI presignUpload(String key, String contentType, long size);

    boolean exists(String key);

    URI presignDownload(String key);
}
