package com.businessmanager.dto.purchase;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreatePurchaseRequest(
    @NotNull UUID supplierId,
    @NotEmpty List<PurchaseItemRequest> items,
    @NotNull BigDecimal paidAmount, 
    String referenceNumber 
) {}