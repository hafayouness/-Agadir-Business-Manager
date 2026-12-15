package com.businessmanager.service;

import com.businessmanager.dto.tenant.TenantDto;
import com.businessmanager.dto.tenant.TenantRequest;

public interface TenantService {
    TenantDto getCurrentTenant();
    TenantDto updateTenant(TenantRequest request);
}