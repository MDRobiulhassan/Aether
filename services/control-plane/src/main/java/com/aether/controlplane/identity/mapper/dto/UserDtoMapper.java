package com.aether.controlplane.identity.mapper.dto;

import com.aether.controlplane.identity.component.AvatarUrlResolver;
import com.aether.controlplane.identity.dto.response.UserResponse;
import com.aether.controlplane.identity.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = AvatarUrlResolver.class)
public interface UserDtoMapper {

    @Mapping(target = "avatarUrl", source = "avatarUrl", qualifiedByName = "avatarUrl")
    @Mapping(target = "hasPassword", expression = "java(user.getPasswordHash() != null)")
    UserResponse toResponse(User user);
}
