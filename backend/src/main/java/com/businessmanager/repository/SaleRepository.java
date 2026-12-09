package com.businessmanager.repository;

import com.businessmanager.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface SaleRepository extends JpaRepository<Sale, UUID> {
    List<Sale> findByTenantIdOrderByCreatedAtDesc(UUID tenantId);
    
    @Query("SELECT SUM(s.totalAmount) FROM Sale s WHERE s.tenant.id = :tenantId AND s.createdAt >= :start AND s.createdAt <= :end")
    BigDecimal sumSalesBetween(@Param("tenantId") UUID tenantId, @Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("SELECT SUM(s.totalAmount) FROM Sale s WHERE s.tenant.id = :tenantId")
    BigDecimal sumTotalRevenue(@Param("tenantId") UUID tenantId);
}