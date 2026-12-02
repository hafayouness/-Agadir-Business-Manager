package com.businessmanager.repository;
import com.businessmanager.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
public interface CustomerRepository extends JpaRepository<Customer, UUID> {
  List<Customer> findByTenantIdOrderByFullNameAsc(UUID tenantId);
    Optional<Customer> findByIdAndTenantId(UUID id, UUID tenantId);
}