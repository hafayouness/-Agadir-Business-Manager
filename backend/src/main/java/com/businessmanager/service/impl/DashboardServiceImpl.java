package com.businessmanager.service.impl;

import com.businessmanager.dto.dashboard.ChartDataDto;
import com.businessmanager.dto.dashboard.DashboardStatsDto;
import com.businessmanager.repository.*;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final SaleRepository saleRepository;
    private final PurchaseRepository purchaseRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;

    @Override
    public DashboardStatsDto getStats() {
        UUID tenantId = TenantContext.requireTenantId();

        
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);
        BigDecimal todaySales = saleRepository.sumSalesBetween(tenantId, startOfDay, endOfDay);
        if (todaySales == null) todaySales = BigDecimal.ZERO;

       
        BigDecimal totalRevenue = saleRepository.sumTotalRevenue(tenantId);
        if (totalRevenue == null) totalRevenue = BigDecimal.ZERO;

        BigDecimal totalPurchases = purchaseRepository.sumTotalPurchases(tenantId);
        if (totalPurchases == null) totalPurchases = BigDecimal.ZERO;

     
        long totalProducts = productRepository.findByTenantId(tenantId).size();
        long lowStock = productRepository.countLowStockProducts(tenantId);

       
        long totalCustomers = customerRepository.findByTenantIdOrderByFullNameAsc(tenantId).size();

        return new DashboardStatsDto(todaySales, totalRevenue, totalPurchases, totalProducts, lowStock, totalCustomers);
    }

    @Override
    public List<ChartDataDto> getSalesChart() {
        UUID tenantId = TenantContext.requireTenantId();
        List<ChartDataDto> chart = new ArrayList<>();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM");

        
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime start = date.atStartOfDay();
            LocalDateTime end = date.atTime(23, 59, 59);
            
            BigDecimal total = saleRepository.sumSalesBetween(tenantId, start, end);
            if (total == null) total = BigDecimal.ZERO;
            
            chart.add(new ChartDataDto(date.format(formatter), total));
        }
        return chart;
    }
}