package org.smartpark.userservice.mapper;

import org.mapstruct.Mapper;
import org.smartpark.userservice.domain.dto.RoleDto;
import org.smartpark.userservice.domain.entity.Role;

import java.util.Set;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    RoleDto toDto(Role role);

    Role toEntity(RoleDto roleDto);

    Set<RoleDto> toDtoSet(Set<Role> roles);

    Set<Role> toEntitySet(Set<RoleDto> roleDtos);
}

