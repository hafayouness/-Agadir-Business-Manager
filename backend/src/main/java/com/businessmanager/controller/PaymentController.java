package com.businessmanager.controller;

import com.businessmanager.dto.payment.*;
import com.businessmanager.dto.response.ApiResponse;
import com.businessmanager.service.PaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('BUSINESS_OWNER', 'MANAGER')")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/customers/{customerId}")
    public ApiResponse<PaymentDto> payCustomerDebt(
            @PathVariable UUID customerId,
            @Valid @RequestBody PaymentRequest request) {

        return ApiResponse.ok(
                paymentService.payCustomerDebt(
                        customerId, request
                )
        );
    }

    @GetMapping("/customers/{customerId}")
    public ApiResponse<PaymentPageDto> getCustomerPayments(
            @PathVariable UUID customerId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ApiResponse.ok(
                paymentService.getCustomerPayments(
                        customerId, page, size
                )
        );
    }

    @PostMapping("/suppliers/{supplierId}")
    public ApiResponse<PaymentDto> paySupplierDebt(
            @PathVariable UUID supplierId,
            @Valid @RequestBody PaymentRequest request) {

        return ApiResponse.ok(
                paymentService.paySupplierDebt(
                        supplierId, request
                )
        );
    }

    @GetMapping("/suppliers/{supplierId}")
    public ApiResponse<PaymentPageDto> getSupplierPayments(
            @PathVariable UUID supplierId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ApiResponse.ok(
                paymentService.getSupplierPayments(
                        supplierId, page, size
                )
        );
    }
}