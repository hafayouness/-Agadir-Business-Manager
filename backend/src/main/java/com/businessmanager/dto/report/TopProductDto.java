package com.businessmanager.dto.report;

import java.math.BigDecimal;
import java.util.UUID;

public record TopProductDto(
    UUID productId,
    String productName,
    Long totalQuantitySold,
    BigDecimal totalRevenue,
    BigDecimal totalProfit
) {}