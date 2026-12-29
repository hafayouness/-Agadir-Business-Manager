package com.businessmanager.service.impl;

import com.businessmanager.dto.supplier.SupplierDto;
import com.businessmanager.dto.supplier.SupplierRequest;
import com.businessmanager.entity.Supplier;
import com.businessmanager.entity.Tenant;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.SupplierRepository;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.SupplierService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.businessmanager.util.MoneyAmounts;
import com.businessmanager.repository.SupplierPaymentRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SupplierServiceImpl implements SupplierService {

    private final SupplierRepository supplierRepository;
    private final SupplierPaymentRepository supplierPaymentRepository;

    @Override
    public List<SupplierDto> getAll() {
        UUID tenantId = TenantContext.requireTenantId();
        return supplierRepository.findByTenantIdOrderByCompanyNameAsc(tenantId) 
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SupplierDto create(SupplierRequest request) {
        UUID tenantId = TenantContext.requireTenantId();
        Tenant tenant = new Tenant(); tenant.setId(tenantId);

        Supplier supplier = new Supplier();
        supplier.setTenant(tenant);
        supplier.setCompanyName(request.companyName());
        supplier.setContactName(request.contactName());
        supplier.setPhone(request.phone());
        supplier.setEmail(request.email());
        supplier.setAddress(request.address());
        supplier.setTotalDebt(
        MoneyAmounts.nonNegative(
                request.initialDebt() != null
                        ? request.initialDebt()
                        : BigDecimal.ZERO
           )
        );

        supplierRepository.save(supplier);
        return mapToDto(supplier);
    }

    @Override
    @Transactional
    public SupplierDto update(UUID id, SupplierRequest request) {

        UUID tenantId = TenantContext.requireTenantId();

        Supplier supplier = supplierRepository
            .findByIdAndTenantIdForUpdate(id, tenantId)
            .orElseThrow(() ->
                    new BusinessException("Fournisseur introuvable"));

        supplier.setCompanyName(request.companyName());
        supplier.setContactName(request.contactName());
        supplier.setPhone(request.phone());
        supplier.setEmail(request.email());
        supplier.setAddress(request.address());

        supplierRepository.save(supplier);

        return mapToDto(supplier);
    }
    @Override
    @Transactional
    public void delete(UUID id) {

        UUID tenantId = TenantContext.requireTenantId();

        Supplier supplier = supplierRepository
            .findByIdAndTenantIdForUpdate(id, tenantId)
            .orElseThrow(() ->
                    new BusinessException("Fournisseur introuvable"));

        if (supplier.getTotalDebt().signum() != 0) {

        throw new BusinessException(
                "Impossible de supprimer un fournisseur ayant une dette"
        );
        }

        if (supplierPaymentRepository
            .existsByTenantIdAndSupplierId(tenantId, id)) {

        throw new BusinessException(
                "Ce fournisseur possède un historique de règlements"
        );
        }

        supplierRepository.delete(supplier);
    }

    private SupplierDto mapToDto(Supplier s) {
        return new SupplierDto(
                s.getId(),
                s.getCompanyName(), 
                s.getContactName(),
                s.getPhone(),
                s.getEmail(),
                s.getAddress(),
                s.getTotalDebt()
        );
    }
}