package com.businessmanager.dto.response;

import com.businessmanager.entity.Role;

import java.util.UUID;

public record UserDto(
        UUID id,
        String email,
        String firstName,
        String lastName,
        Role role,
        UUID tenantId,
        String tenantName
) {}