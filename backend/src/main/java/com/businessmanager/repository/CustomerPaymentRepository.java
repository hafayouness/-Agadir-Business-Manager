package com.businessmanager.repository;

import com.businessmanager.entity.CustomerPayment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CustomerPaymentRepository
        extends JpaRepository<CustomerPayment, UUID> {

    Page<CustomerPayment> findByTenantIdAndCustomerIdOrderByCreatedAtDescIdDesc(
            UUID tenantId,
            UUID customerId,
            Pageable pageable
    );

    Optional<CustomerPayment> findByTenantIdAndRequestId(
            UUID tenantId,
            UUID requestId
    );

    boolean existsByTenantIdAndCustomerId(
            UUID tenantId,
            UUID customerId
    );
}