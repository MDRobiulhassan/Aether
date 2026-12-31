package com.aether.controlplane.project.serviceimpl;

import com.aether.controlplane.audit.enums.AuditAction;
import com.aether.controlplane.audit.event.AuditEvent;
import com.aether.controlplane.common.exception.ResourceNotFoundException;
import com.aether.controlplane.project.component.EnvironmentFinder;
import com.aether.controlplane.project.component.EnvironmentVariableCipher;
import com.aether.controlplane.project.dto.request.environmentvariable.SetEnvironmentVariableRequest;
import com.aether.controlplane.project.dto.response.environmentvariable.EnvironmentVariableResponse;
import com.aether.controlplane.project.entity.EnvironmentVariable;
import com.aether.controlplane.project.entity.ProjectEnvironment;
import com.aether.controlplane.project.mapper.dto.EnvironmentVariableDtoMapper;
import com.aether.controlplane.project.mapper.entity.EnvironmentVariableEntityMapper;
import com.aether.controlplane.project.repository.EnvironmentVariableRepository;
import com.aether.controlplane.project.service.EnvironmentVariableService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnvironmentVariableServiceImpl implements EnvironmentVariableService {

    private final EnvironmentVariableRepository environmentVariableRepository;
    private final EnvironmentFinder environmentFinder;
    private final EnvironmentVariableCipher environmentVariableCipher;
    private final EnvironmentVariableDtoMapper environmentVariableDtoMapper;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:manage')")
    @Transactional
    public EnvironmentVariableResponse setVariable(UUID projectId, UUID environmentId, String name,
                                                   SetEnvironmentVariableRequest request) {
        ProjectEnvironment environment = environmentFinder.getModifiableById(projectId, environmentId);
        EnvironmentVariable variable = environmentVariableRepository
            .findByEnvironmentIdAndName(environment.getId(), name)
            .orElseGet(() -> EnvironmentVariableEntityMapper.toEntity(environment, name));

        environmentVariableCipher.encryptInto(variable, request.value());
        variable.setSecret(request.secret());
        EnvironmentVariable savedVariable = environmentVariableRepository.saveAndFlush(variable);

        publishAuditEvent(AuditAction.ENVIRONMENT_VARIABLE_SET, savedVariable);
        return environmentVariableDtoMapper.toResponse(savedVariable);
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.canReadProjects()")
    @Transactional(readOnly = true)
    public List<EnvironmentVariableResponse> listVariables(UUID projectId, UUID environmentId) {
        ProjectEnvironment environment = environmentFinder.getById(projectId, environmentId);
        return environmentVariableRepository.findByEnvironmentIdOrderByNameAsc(environment.getId())
            .stream()
            .map(environmentVariableDtoMapper::toResponse)
            .toList();
    }

    @Override
    @PreAuthorize("@organizationAuthorizer.hasPermission('project:manage')")
    @Transactional
    public void deleteVariable(UUID projectId, UUID environmentId, String name) {
        ProjectEnvironment environment = environmentFinder.getModifiableById(projectId, environmentId);
        EnvironmentVariable variable = environmentVariableRepository
            .findByEnvironmentIdAndName(environment.getId(), name)
            .orElseThrow(() -> new ResourceNotFoundException("Environment variable"));
        environmentVariableRepository.delete(variable);
        publishAuditEvent(AuditAction.ENVIRONMENT_VARIABLE_DELETED, variable);
    }

    private void publishAuditEvent(AuditAction action, EnvironmentVariable variable) {
        eventPublisher.publishEvent(new AuditEvent(action, variable.getId(), Map.of(
            "name", variable.getName(),
            "secret", variable.isSecret(),
            "environmentId", variable.getEnvironment().getId())));
    }
}
