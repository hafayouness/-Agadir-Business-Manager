package com.businessmanager.controller;

import com.businessmanager.dto.category.CategoryDto;
import com.businessmanager.dto.category.CategoryRequest;
import com.businessmanager.dto.response.ApiResponse;
import com.businessmanager.service.CategoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER','MANAGER','CASHIER','STOCK_MANAGER')")
    public ApiResponse<List<CategoryDto>> getAll() {

        return ApiResponse.ok(
                categoryService.getAllCategories()
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER','MANAGER','CASHIER','STOCK_MANAGER')")
    public ApiResponse<CategoryDto> getById(
            @PathVariable UUID id) {

        return ApiResponse.ok(
                categoryService.getCategoryById(id)
        );
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER','MANAGER','STOCK_MANAGER')")
    public ApiResponse<CategoryDto> create(
            @Valid @RequestBody CategoryRequest request) {

        return ApiResponse.ok(
                categoryService.createCategory(request)
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER','MANAGER','STOCK_MANAGER')")
    public ApiResponse<CategoryDto> update(
            @PathVariable UUID id,
            @Valid @RequestBody CategoryRequest request) {

        return ApiResponse.ok(
                categoryService.updateCategory(id, request)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER','MANAGER')")
    public ApiResponse<Void> delete(@PathVariable UUID id) {

        categoryService.deleteCategory(id);

        return ApiResponse.ok(null);
    }
}