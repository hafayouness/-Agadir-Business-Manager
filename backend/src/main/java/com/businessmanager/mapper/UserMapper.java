package com.businessmanager.mapper;

import com.businessmanager.dto.response.UserDto;
import com.businessmanager.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "tenantId", source = "tenant.id")
    @Mapping(target = "tenantName", source = "tenant.name")
    UserDto toDto(User user);
}