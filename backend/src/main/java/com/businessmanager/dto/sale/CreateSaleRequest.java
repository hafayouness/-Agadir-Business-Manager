package com.businessmanager.dto.sale;

import com.businessmanager.entity.PaymentMethod;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateSaleRequest(
    UUID customerId,
    @NotEmpty List<SaleItemRequest> items,
    @NotNull PaymentMethod paymentMethod,
    @NotNull BigDecimal paidAmount
) {}