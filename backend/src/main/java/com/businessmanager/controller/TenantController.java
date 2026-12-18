package com.businessmanager.controller;

import com.businessmanager.dto.response.ApiResponse;
import com.businessmanager.dto.tenant.TenantDto;
import com.businessmanager.dto.tenant.TenantRequest;
import com.businessmanager.entity.Tenant;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.TenantRepository;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.FileStorageService;
import com.businessmanager.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
@RestController
@RequestMapping("/api/tenant")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;
    private final FileStorageService fileStorageService;
    private final TenantRepository tenantRepository;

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
    
    @PostMapping("/logo")
    @PreAuthorize("hasRole('BUSINESS_OWNER')")
    public ApiResponse<TenantDto> uploadLogo(@RequestParam("file") MultipartFile file) {
        String url = fileStorageService.storeFile(file);
        
        Tenant tenant = tenantRepository.findById(TenantContext.requireTenantId())
                .orElseThrow(() -> new BusinessException("Entreprise introuvable"));
        tenant.setLogoUrl(url);
        tenantRepository.save(tenant);

        return ApiResponse.ok(tenantService.getCurrentTenant());
    }
}