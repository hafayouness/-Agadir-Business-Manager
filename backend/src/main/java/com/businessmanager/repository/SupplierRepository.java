package com.businessmanager.repository;

import com.businessmanager.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SupplierRepository extends JpaRepository<Supplier, UUID> {
    List<Supplier> findByTenantIdOrderByCompanyNameAsc(UUID tenantId); 
    Optional<Supplier> findByIdAndTenantId(UUID id, UUID tenantId);
    }