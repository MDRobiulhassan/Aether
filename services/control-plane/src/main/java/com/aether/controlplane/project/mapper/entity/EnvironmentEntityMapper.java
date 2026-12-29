package com.aether.controlplane.project.mapper.entity;

import com.aether.controlplane.project.entity.Project;
import com.aether.controlplane.project.entity.ProjectEnvironment;
import lombok.experimental.UtilityClass;

@UtilityClass
public class EnvironmentEntityMapper {

    public static ProjectEnvironment toEntity(Project project, String name) {
        ProjectEnvironment environment = new ProjectEnvironment();
        environment.setOrganization(project.getOrganization());
        environment.setProject(project);
        environment.setName(name);
        return environment;
    }
}
