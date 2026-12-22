package com.aether.controlplane.identity.dto.response;

import java.net.URI;

public record AvatarUploadResponse(URI uploadUrl, String key) {
}
