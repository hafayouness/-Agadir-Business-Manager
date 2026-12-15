package com.businessmanager.dto.tenant;

import java.util.UUID;

public record TenantDto(
    UUID id,
    String name,
    String slug,
    String address,
    String phone,
    String email,
    String ice,
    String rc,
    String patente,
    String logoUrl
) {}