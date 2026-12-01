package com.businessmanager.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "suppliers", indexes = {
    @Index(name = "idx_supplier_tenant", columnList = "tenant_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Supplier extends BaseTenantEntity {

    @Column(nullable = false)
    private String companyName;

    private String contactName;
    private String phone;
    private String email;
    private String address;

    @Builder.Default
    @Column(nullable = false)
    private BigDecimal totalDebt = BigDecimal.ZERO;
}