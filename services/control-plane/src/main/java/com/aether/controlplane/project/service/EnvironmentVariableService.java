package com.aether.controlplane.project.service;


import com.aether.controlplane.project.dto.request.environmentvariable.SetEnvironmentVariableRequest;
import com.aether.controlplane.project.dto.response.environmentvariable.EnvironmentVariableResponse;

import java.util.List;
import java.util.UUID;

public interface EnvironmentVariableService {

    EnvironmentVariableResponse setVariable(UUID projectId, UUID environmentId, String name,
                                            SetEnvironmentVariableRequest request);

    List<EnvironmentVariableResponse> listVariables(UUID projectId, UUID environmentId);

    void deleteVariable(UUID projectId, UUID environmentId, String name);
}
