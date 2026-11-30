package com.businessmanager.dto.product;

import java.math.BigDecimal;
import java.util.UUID;

public record ProductDto(
    UUID id,
    String name,
    String sku,
    String barcode,
    BigDecimal sellingPrice,
    BigDecimal purchasePrice,
    Integer currentStock,
    Integer minimumStock,
    UUID categoryId,
    String categoryName,
    boolean active
) {}