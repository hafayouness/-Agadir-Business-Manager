package com.businessmanager.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
    name = "supplier_payments",
    indexes = {
        @Index(
            name = "idx_supplier_payment_tenant",
            columnList = "tenant_id, supplier_id"
        )
    },
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_supplier_payment_request",
            columnNames = {"tenant_id", "request_id"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupplierPayment extends BaseTenantEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(name = "request_id", nullable = false, updatable = false)
    private UUID requestId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal debtBefore;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal debtAfter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SettlementMethod paymentMethod;

    @Column(length = 100)
    private String reference;

    @Column(length = 255)
    private String note;
}