package com.businessmanager.dto.sale;

import com.businessmanager.entity.PaymentMethod;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record SaleDto(
    UUID id, 
    String invoiceNumber, 
    BigDecimal totalAmount, 
    BigDecimal paidAmount,
    BigDecimal changeAmount, 
    PaymentMethod paymentMethod, 
    LocalDateTime createdAt, 
    List<SaleItemDto> items
) {}