package com.businessmanager.dto.tenant;

import jakarta.validation.constraints.NotBlank;

public record TenantRequest(
    @NotBlank String name,
    String address,
    String phone,
    String email,
    String ice,
    String rc,
    String patente,
    String logoUrl
) {}