package com.aether.controlplane.common.exception;

import lombok.Getter;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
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

    public ApiException withExtension(String name, Object value) {
        extensions.put(name, value);
        return this;
    }
}
