package com.aether.controlplane.common.exception;

import java.util.LinkedHashMap;
import java.util.Map;

public class ApiException extends RuntimeException {

    private final ErrorCode errorCode;
    private final Map<String, Object> extensions = new LinkedHashMap<>();

    public ApiException(ErrorCode errorCode, String detail) {
        this(errorCode, detail, null);
    }

    public ApiException(ErrorCode errorCode, String detail, Throwable cause) {
        super(detail, cause, false, errorCode.getStatus().is5xxServerError());
        this.errorCode = errorCode;
    }

    public ApiException with(String key, Object value) {
        extensions.put(key, value);
        return this;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public Map<String, Object> getExtensions() {
        return extensions;
    }
}
