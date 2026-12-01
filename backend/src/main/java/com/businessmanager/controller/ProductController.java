package com.businessmanager.controller;

import com.businessmanager.dto.product.ProductDto;
import com.businessmanager.dto.product.ProductRequest;
import com.businessmanager.dto.response.ApiResponse;
import com.businessmanager.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'CASHIER', 'STOCK_MANAGER')")
    public ApiResponse<List<ProductDto>> getAll() {
        return ApiResponse.ok(productService.getAllProducts());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'CASHIER', 'STOCK_MANAGER')")
    public ApiResponse<ProductDto> getById(@PathVariable UUID id) {
        return ApiResponse.ok(productService.getProductById(id));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'STOCK_MANAGER')")
    public ApiResponse<ProductDto> create(@Valid @RequestBody ProductRequest request) {
        return ApiResponse.ok(productService.createProduct(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'STOCK_MANAGER')")
    public ApiResponse<ProductDto> update(@PathVariable UUID id, @Valid @RequestBody ProductRequest request) {
        return ApiResponse.ok(productService.updateProduct(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER')")
    public ApiResponse<Void> delete(@PathVariable UUID id) {
        productService.deleteProduct(id);
        return ApiResponse.ok(null);
    }
}