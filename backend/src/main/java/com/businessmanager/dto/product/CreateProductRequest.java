package com.businessmanager.dto.product;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record CreateProductRequest(
    @NotBlank(message = "Le nom est requis") String name,
    String sku,
    String barcode,
    @NotNull @Min(0) BigDecimal sellingPrice,
    @NotNull @Min(0) BigDecimal purchasePrice,
    @NotNull @Min(0) Integer currentStock,
    @NotNull @Min(0) Integer minimumStock,
    UUID categoryId
) {}