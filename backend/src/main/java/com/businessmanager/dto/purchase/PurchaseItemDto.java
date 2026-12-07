package com.businessmanager.dto.purchase;

import java.math.BigDecimal;
import java.util.UUID;

public record PurchaseItemDto(
    UUID productId,
    String productName,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal totalPrice
) {}