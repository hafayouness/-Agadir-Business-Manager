package com.businessmanager.controller;

import com.businessmanager.dto.response.ApiResponse;
import com.businessmanager.dto.stock.StockAdjustmentRequest;
import com.businessmanager.dto.stock.StockMovementDto;
import com.businessmanager.dto.stock.StockMovementPageDto;
import com.businessmanager.dto.stock.StockAlertDto;
import com.businessmanager.service.StockService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'STOCK_MANAGER')")
public class StockController {

    private final StockService stockService;

    @GetMapping("/movements")
    public ApiResponse<StockMovementPageDto> getMovements(
            @RequestParam(required = false) UUID productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ApiResponse.ok(
                stockService.getMovements(productId, page, size)
        );
    }

    @PostMapping("/adjustments")
    public ApiResponse<StockMovementDto> adjustStock(
            @Valid @RequestBody StockAdjustmentRequest request) {

        return ApiResponse.ok(
                stockService.adjustStock(request)
        );
    }

    @GetMapping("/alerts")
    public ApiResponse<List<StockAlertDto>> getAlerts() {

        return ApiResponse.ok(
                stockService.getLowStockAlerts()
        );
    }
}