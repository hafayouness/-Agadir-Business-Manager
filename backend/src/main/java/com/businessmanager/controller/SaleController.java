package com.businessmanager.controller;

import com.businessmanager.dto.response.ApiResponse;
import com.businessmanager.dto.sale.CreateSaleRequest;
import com.businessmanager.dto.sale.SaleDto;
import com.businessmanager.service.SaleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'CASHIER')")
    public ApiResponse<SaleDto> createSale(@Valid @RequestBody CreateSaleRequest request) {
        return ApiResponse.ok(saleService.createSale(request));
    }
     @GetMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER')")
    public ApiResponse<List<SaleDto>> getAllSales() {
        return ApiResponse.ok(saleService.getAllSales());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'CASHIER')")
    public ApiResponse<SaleDto> getSaleById(@PathVariable UUID id) {
        return ApiResponse.ok(saleService.getSaleById(id));
    }
}