package com.businessmanager.service;

import com.businessmanager.dto.payment.PaymentRequest;
import com.businessmanager.dto.payment.PaymentDto;
import com.businessmanager.dto.payment.PaymentPageDto;

import java.util.UUID;

public interface PaymentService {

    PaymentDto payCustomerDebt(
            UUID customerId,
            PaymentRequest request
    );

    PaymentDto paySupplierDebt(
            UUID supplierId,
            PaymentRequest request
    );

    PaymentPageDto getCustomerPayments(
            UUID customerId,
            int page,
            int size
    );

    PaymentPageDto getSupplierPayments(
            UUID supplierId,
            int page,
            int size
    );
}