package com.businessmanager.dto.sale;

import java.math.BigDecimal;
import java.util.UUID;

public record SaleItemDto(
    UUID productId, 
    String productName, 
    Integer quantity, 
    BigDecimal unitPrice, 
    BigDecimal totalPrice
) {}