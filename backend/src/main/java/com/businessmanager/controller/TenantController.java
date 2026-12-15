package com.businessmanager.controller;

import com.businessmanager.dto.response.ApiResponse;
import com.businessmanager.dto.tenant.TenantDto;
import com.businessmanager.dto.tenant.TenantRequest;
import com.businessmanager.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tenant")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    @GetMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER')")
    public ApiResponse<TenantDto> getCurrent() {
        return ApiResponse.ok(tenantService.getCurrentTenant());
    }

    @PutMapping
    @PreAuthorize("hasRole('BUSINESS_OWNER')")
    public ApiResponse<TenantDto> update(@Valid @RequestBody TenantRequest request) {
        return ApiResponse.ok(tenantService.updateTenant(request));
    }
}