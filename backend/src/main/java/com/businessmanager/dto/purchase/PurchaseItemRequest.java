package com.businessmanager.dto.purchase;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;

public record PurchaseItemRequest(
    @NotNull UUID productId,
    @NotNull @Min(1) Integer quantity,
    @NotNull @Min(0) BigDecimal unitPrice
) {}