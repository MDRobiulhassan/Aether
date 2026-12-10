package com.aether.controlplane.common.exception;

public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String resource) {
        super(ErrorCode.RESOURCE_NOT_FOUND, resource + " not found.");
        with("resource", resource);
    }
}
