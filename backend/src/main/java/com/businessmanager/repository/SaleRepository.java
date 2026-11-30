package com.businessmanager.repository;
import com.businessmanager.entity.Sale;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;
public interface SaleRepository extends JpaRepository<Sale, UUID> {}