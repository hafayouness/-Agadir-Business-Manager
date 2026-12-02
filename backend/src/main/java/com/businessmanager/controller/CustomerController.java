package com.businessmanager.controller;

import com.businessmanager.dto.customer.CustomerDto;
import com.businessmanager.dto.customer.CustomerRequest;
import com.businessmanager.dto.response.ApiResponse;
import com.businessmanager.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'CASHIER')")
    public ApiResponse<List<CustomerDto>> getAll() {
        return ApiResponse.ok(customerService.getAll());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER', 'CASHIER')")
    public ApiResponse<CustomerDto> create(@Valid @RequestBody CustomerRequest request) {
        return ApiResponse.ok(customerService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER')")
    public ApiResponse<CustomerDto> update(@PathVariable UUID id, @Valid @RequestBody CustomerRequest request) {
        return ApiResponse.ok(customerService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER')")
    public ApiResponse<Void> delete(@PathVariable UUID id) {
        customerService.delete(id);
        return ApiResponse.ok(null);
    }
}