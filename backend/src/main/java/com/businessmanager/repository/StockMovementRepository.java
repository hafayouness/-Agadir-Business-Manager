package com.businessmanager.repository;

import com.businessmanager.entity.StockMovement;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface StockMovementRepository
        extends JpaRepository<StockMovement, UUID> {

    Page<StockMovement> findByTenantIdOrderByCreatedAtDescIdDesc(
            UUID tenantId,
            Pageable pageable
    );

    Page<StockMovement> findByTenantIdAndProductIdOrderByCreatedAtDescIdDesc(
            UUID tenantId,
            UUID productId,
            Pageable pageable
    );

    boolean existsByTenantIdAndProductId(
            UUID tenantId,
            UUID productId
    );
}