package com.businessmanager.repository;

import com.businessmanager.entity.SupplierPayment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface SupplierPaymentRepository
        extends JpaRepository<SupplierPayment, UUID> {

    Page<SupplierPayment> findByTenantIdAndSupplierIdOrderByCreatedAtDescIdDesc(
            UUID tenantId,
            UUID supplierId,
            Pageable pageable
    );

    Optional<SupplierPayment> findByTenantIdAndRequestId(
            UUID tenantId,
            UUID requestId
    );

    boolean existsByTenantIdAndSupplierId(
            UUID tenantId,
            UUID supplierId
    );
}