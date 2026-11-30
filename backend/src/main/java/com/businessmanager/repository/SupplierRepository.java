package com.businessmanager.repository;
import com.businessmanager.entity.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface SupplierRepository extends JpaRepository<Supplier, UUID> {}