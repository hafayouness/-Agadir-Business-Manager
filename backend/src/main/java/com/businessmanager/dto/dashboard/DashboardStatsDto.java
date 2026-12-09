package com.businessmanager.dto.dashboard;

import java.math.BigDecimal;

public record DashboardStatsDto(
    BigDecimal todaySales,
    BigDecimal totalRevenue,
    BigDecimal totalPurchases,
    Long totalProducts,
    Long lowStockProducts,
    Long totalCustomers
) {}