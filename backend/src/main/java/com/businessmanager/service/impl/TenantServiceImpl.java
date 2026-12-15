package com.businessmanager.service.impl;

import com.businessmanager.dto.tenant.TenantDto;
import com.businessmanager.dto.tenant.TenantRequest;
import com.businessmanager.entity.Tenant;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.TenantRepository;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.TenantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TenantServiceImpl implements TenantService {

    private final TenantRepository tenantRepository;

    @Override
    public TenantDto getCurrentTenant() {
        UUID tenantId = TenantContext.requireTenantId();
        Tenant t = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new BusinessException("Entreprise introuvable"));
        return mapToDto(t);
    }

    @Override
    @Transactional
    public TenantDto updateTenant(TenantRequest request) {
        UUID tenantId = TenantContext.requireTenantId();
        Tenant t = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new BusinessException("Entreprise introuvable"));

        t.setName(request.name());
        t.setAddress(request.address());
        t.setPhone(request.phone());
        t.setEmail(request.email());
        t.setIce(request.ice());
        t.setRc(request.rc());
        t.setPatente(request.patente());
        t.setLogoUrl(request.logoUrl());

        tenantRepository.save(t);
        return mapToDto(t);
    }

    private TenantDto mapToDto(Tenant t) {
        return new TenantDto(
                t.getId(), t.getName(), t.getSlug(),
                t.getAddress(), t.getPhone(), t.getEmail(),
                t.getIce(), t.getRc(), t.getPatente(), t.getLogoUrl()
        );
    }
}