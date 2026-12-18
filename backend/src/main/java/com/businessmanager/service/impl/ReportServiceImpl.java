package com.businessmanager.service.impl;

import com.businessmanager.dto.report.StockValueDto;
import com.businessmanager.dto.report.TopProductDto;
import com.businessmanager.entity.Product;
import com.businessmanager.repository.ProductRepository;
import com.businessmanager.repository.SaleRepository;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;

    @Override
    public List<TopProductDto> getTopProducts() {
        UUID tenantId = TenantContext.requireTenantId();
        return saleRepository.findTopProducts(tenantId);
    }

    @Override
    public StockValueDto getStockValue() {
        UUID tenantId = TenantContext.requireTenantId();
        List<Product> products = productRepository.findByTenantId(tenantId);

        BigDecimal purchaseValue = BigDecimal.ZERO;
        BigDecimal sellingValue = BigDecimal.ZERO;
        long totalQuantity = 0;

        for (Product p : products) {
            purchaseValue = purchaseValue.add(p.getPurchasePrice().multiply(BigDecimal.valueOf(p.getCurrentStock())));
            sellingValue = sellingValue.add(p.getSellingPrice().multiply(BigDecimal.valueOf(p.getCurrentStock())));
            totalQuantity += p.getCurrentStock();
        }

        return new StockValueDto(purchaseValue, sellingValue, (long) products.size(), totalQuantity);
    }
}