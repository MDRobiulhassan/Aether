package com.aether.controlplane.project.service;

import com.aether.controlplane.project.dto.request.environment.CreateEnvironmentRequest;
import com.aether.controlplane.project.dto.response.environment.EnvironmentResponse;

import java.util.List;
import java.util.UUID;

public interface EnvironmentService {

    EnvironmentResponse createEnvironment(UUID projectId, CreateEnvironmentRequest request);

    List<EnvironmentResponse> listEnvironments(UUID projectId);

    void deleteEnvironment(UUID projectId, UUID environmentId);
}
