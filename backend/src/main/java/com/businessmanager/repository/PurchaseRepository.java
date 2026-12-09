package com.businessmanager.repository;

import com.businessmanager.entity.Purchase;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PurchaseRepository extends JpaRepository<Purchase, UUID> {
    List<Purchase> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
    Optional<Purchase> findByIdAndTenantId(UUID id, UUID tenantId);

    @Query("SELECT SUM(p.totalAmount) FROM Purchase p WHERE p.tenant.id = :tenantId")
    BigDecimal sumTotalPurchases(@Param("tenantId") UUID tenantId);
}