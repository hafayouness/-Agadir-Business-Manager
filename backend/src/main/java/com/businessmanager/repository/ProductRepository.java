package com.businessmanager.repository;

import com.businessmanager.entity.Product;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository
        extends JpaRepository<Product, UUID> {

    List<Product> findByTenantId(UUID tenantId);

    Optional<Product> findByIdAndTenantId(
            UUID id, UUID tenantId
    );

    Optional<Product> findByBarcodeAndTenantId(
            String barcode, UUID tenantId
    );

    boolean existsByTenantIdAndCategoryId(
            UUID tenantId, UUID categoryId
    );

    @Query("""
        SELECT COUNT(p) FROM Product p
        WHERE p.tenant.id = :tenantId
        AND p.currentStock <= p.minimumStock
    """)
    Long countLowStockProducts(
            @Param("tenantId") UUID tenantId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT p FROM Product p
        WHERE p.id = :id
        AND p.tenant.id = :tenantId
    """)
    Optional<Product> findByIdAndTenantIdForUpdate(
            @Param("id") UUID id,
            @Param("tenantId") UUID tenantId
    );

    @Query("""
        SELECT p FROM Product p
        WHERE p.tenant.id = :tenantId
        AND p.active = true
        AND p.currentStock <= p.minimumStock
        ORDER BY p.currentStock ASC
    """)
    List<Product> findLowStockProducts(
            @Param("tenantId") UUID tenantId
    );
}