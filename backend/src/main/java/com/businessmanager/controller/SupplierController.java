package com.businessmanager.controller;

import com.businessmanager.dto.supplier.SupplierDto;
import com.businessmanager.dto.supplier.SupplierRequest;
import com.businessmanager.dto.response.ApiResponse;
import com.businessmanager.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/Suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService SupplierService;

    @GetMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'CASHIER')")
    public ApiResponse<List<SupplierDto>> getAll() {
        return ApiResponse.ok(SupplierService.getAll());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'CASHIER')")
    public ApiResponse<SupplierDto> create(@Valid @RequestBody SupplierRequest request) {
        return ApiResponse.ok(SupplierService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER')")
    public ApiResponse<SupplierDto> update(@PathVariable UUID id, @Valid @RequestBody SupplierRequest request) {
        return ApiResponse.ok(SupplierService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER')")
    public ApiResponse<Void> delete(@PathVariable UUID id) {
        SupplierService.delete(id);
        return ApiResponse.ok(null);
    }
}