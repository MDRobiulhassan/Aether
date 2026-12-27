package com.aether.controlplane.common.exception;

public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String resourceName) {
        super(ErrorCode.RESOURCE_NOT_FOUND, resourceName + " not found.");
        withExtension("resource", resourceName);
    }
}
