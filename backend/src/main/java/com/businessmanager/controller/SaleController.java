package com.businessmanager.controller;

import com.businessmanager.dto.response.ApiResponse;
import com.businessmanager.dto.sale.CreateSaleRequest;
import com.businessmanager.dto.sale.SaleDto;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.SaleRepository;
import com.businessmanager.service.PdfService;
import com.businessmanager.service.SaleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.businessmanager.security.TenantContext;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;
    private final SaleRepository saleRepository;
    private final PdfService pdfService;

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

    @GetMapping("/{id}/invoice")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'CASHIER')")
    public ResponseEntity<InputStreamResource> downloadInvoice(@PathVariable UUID id) {
     
        UUID tenantId = TenantContext.requireTenantId();

        var sale = saleRepository
        .findByIdAndTenantId(id, tenantId)
        .orElseThrow(() ->
            new BusinessException("Vente introuvable"));

        var bis = pdfService.generateInvoice(sale);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "attachment; filename=facture_" + sale.getInvoiceNumber() + ".pdf");

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.APPLICATION_PDF)
                .body(new InputStreamResource(bis));
    }
}