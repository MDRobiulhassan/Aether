package com.aether.controlplane.project.mapper.dto;

import com.aether.controlplane.project.component.EnvironmentVariableCipher;
import com.aether.controlplane.project.dto.response.environmentvariable.EnvironmentVariableResponse;
import com.aether.controlplane.project.entity.EnvironmentVariable;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EnvironmentVariableDtoMapper {

    private final EnvironmentVariableCipher environmentVariableCipher;

    public EnvironmentVariableResponse toResponse(EnvironmentVariable variable) {
        String visibleValue = variable.isSecret() ? null : environmentVariableCipher.decrypt(variable);
        return new EnvironmentVariableResponse(
            variable.getName(), visibleValue, variable.isSecret(), variable.getUpdatedAt());
    }
}
