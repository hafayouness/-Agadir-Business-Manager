package com.businessmanager.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "customers", indexes = {
    @Index(name = "idx_customer_tenant", columnList = "tenant_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer extends BaseTenantEntity {

    @Column(nullable = false)
    private String fullName;

    private String phone;
    private String email;
    private String address;

    @Column(nullable = false)
    private BigDecimal totalDebt = BigDecimal.ZERO;
}
