package com.businessmanager.dto.report;

import java.math.BigDecimal;

public record StockValueDto(
    BigDecimal totalPurchaseValue, 
    BigDecimal totalSellingValue,
    Long totalProducts,
    Long totalQuantity
) {}