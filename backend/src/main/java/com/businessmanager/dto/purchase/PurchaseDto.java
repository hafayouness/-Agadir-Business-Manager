package com.businessmanager.dto.purchase;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PurchaseDto(
    UUID id,
    String referenceNumber,
    UUID supplierId,
    String supplierName,
    BigDecimal totalAmount,
    BigDecimal paidAmount,
    BigDecimal remainingDebt,
    LocalDateTime createdAt,
    List<PurchaseItemDto> items
) {}