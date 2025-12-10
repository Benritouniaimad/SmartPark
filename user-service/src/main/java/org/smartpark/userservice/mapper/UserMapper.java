package org.smartpark.userservice.mapper;

import org.mapstruct.*;
import org.smartpark.userservice.domain.dto.UserCreateUpdateDto;
import org.smartpark.userservice.domain.dto.UserReadDto;
import org.smartpark.userservice.domain.entity.User;

@Mapper(componentModel = "spring", uses = {RoleMapper.class})
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "roles", ignore = true)
    User toEntity(UserCreateUpdateDto dto);

    UserReadDto toReadDto(User user);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "roles", ignore = true)
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void partialUpdate(UserCreateUpdateDto dto, @MappingTarget User user);
}

