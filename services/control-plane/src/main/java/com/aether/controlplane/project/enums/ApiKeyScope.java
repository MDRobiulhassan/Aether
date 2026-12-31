package com.aether.controlplane.project.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ApiKeyScope {

    PROJECT_READ("project:read"),
    PROJECT_MANAGE("project:manage");

    @JsonValue
    private final String code;
}
