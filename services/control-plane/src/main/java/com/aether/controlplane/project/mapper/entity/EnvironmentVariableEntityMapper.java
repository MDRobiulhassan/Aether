package com.aether.controlplane.project.mapper.entity;

import com.aether.controlplane.project.entity.EnvironmentVariable;
import com.aether.controlplane.project.entity.ProjectEnvironment;
import lombok.experimental.UtilityClass;

@UtilityClass
public class EnvironmentVariableEntityMapper {

    public static EnvironmentVariable toEntity(ProjectEnvironment environment, String name) {
        EnvironmentVariable variable = new EnvironmentVariable();
        variable.setOrganization(environment.getOrganization());
        variable.setEnvironment(environment);
        variable.setName(name);
        return variable;
    }
}
