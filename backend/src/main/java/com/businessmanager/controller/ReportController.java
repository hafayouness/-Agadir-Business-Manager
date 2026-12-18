package com.businessmanager.controller;

import com.businessmanager.dto.report.StockValueDto;
import com.businessmanager.dto.report.TopProductDto;
import com.businessmanager.dto.response.ApiResponse;
import com.businessmanager.service.ExcelExportService;
import com.businessmanager.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final ExcelExportService excelExportService;

    @GetMapping("/top-products")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER')")
    public ApiResponse<List<TopProductDto>> getTopProducts() {
        return ApiResponse.ok(reportService.getTopProducts());
    }

    @GetMapping("/stock-value")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER')")
    public ApiResponse<StockValueDto> getStockValue() {
        return ApiResponse.ok(reportService.getStockValue());
    }

    @GetMapping("/export/products")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER')")
    public ResponseEntity<InputStreamResource> exportProducts() {
        var bis = excelExportService.exportProducts();
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=produits.xlsx");
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(new InputStreamResource(bis));
    }
}