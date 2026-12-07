package com.businessmanager.controller;

import com.businessmanager.dto.purchase.CreatePurchaseRequest;
import com.businessmanager.dto.purchase.PurchaseDto;
import com.businessmanager.dto.response.ApiResponse;
import com.businessmanager.service.PurchaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    @GetMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'STOCK_MANAGER')")
    public ApiResponse<List<PurchaseDto>> getAll() {
        return ApiResponse.ok(purchaseService.getAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'STOCK_MANAGER')")
    public ApiResponse<PurchaseDto> getById(@PathVariable UUID id) {
        return ApiResponse.ok(purchaseService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'STOCK_MANAGER')")
    public ApiResponse<PurchaseDto> create(@Valid @RequestBody CreatePurchaseRequest request) {
        return ApiResponse.ok(purchaseService.create(request));
    }
}