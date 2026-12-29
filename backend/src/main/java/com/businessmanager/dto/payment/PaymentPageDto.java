package com.businessmanager.dto.payment;

import java.util.List;

public record PaymentPageDto(

        List<PaymentDto> content,
        int page,
        int size,
        long totalElements,
        int totalPages

) {}