package com.aether.controlplane.identity.mapper.dto;

import com.aether.controlplane.identity.dto.response.UserResponse;
import com.aether.controlplane.identity.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserDtoMapper {

    UserResponse toResponse(User user);
}
