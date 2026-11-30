package com.businessmanager.repository;

import com.businessmanager.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository extends JpaRepository<Product, UUID> {
    
    // Spring Data JPA génère automatiquement la requête SQL avec la clause WHERE tenant_id = ?
    // Mais ici, on utilisera le filtre Hibernate global.
    
    Optional<Product> findByBarcode(String barcode);
    
    List<Product> findByCurrentStockLessThanEqual(Integer threshold);
    
    List<Product> findByActiveTrue();
}