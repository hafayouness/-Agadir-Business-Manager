package com.businessmanager.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products", indexes = {
    @Index(name = "idx_product_tenant", columnList = "tenant_id"),
    @Index(name = "idx_product_sku", columnList = "sku"),
    @Index(name = "idx_product_barcode", columnList = "barcode")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product extends BaseTenantEntity {

    @Column(nullable = false)
    private String name;

    @Column(unique = true)
    private String sku;

    private String barcode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;
     
    @Builder.Default
    @Column(nullable = false)
    private BigDecimal purchasePrice = BigDecimal.ZERO;
     
    @Builder.Default
    @Column(nullable = false)
    private BigDecimal sellingPrice = BigDecimal.ZERO;
     
    @Builder.Default
    @Column(nullable = false)
    private Integer currentStock = 0;

    @Builder.Default
    @Column(nullable = false)
    private Integer minimumStock = 5;


    @Builder.Default
    @Column(nullable = false)
    private boolean active = true;

    private String imageUrl;
}