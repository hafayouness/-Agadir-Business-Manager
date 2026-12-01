package com.businessmanager.service;

import com.businessmanager.dto.sale.CreateSaleRequest;
import com.businessmanager.dto.sale.SaleDto;

import java.util.List;
import java.util.UUID;

public interface SaleService {
    SaleDto createSale(CreateSaleRequest request);
     List<SaleDto> getAllSales();
    SaleDto getSaleById(UUID id);
}