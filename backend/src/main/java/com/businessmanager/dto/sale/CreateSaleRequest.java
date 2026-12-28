package com.businessmanager.dto.sale;

import com.businessmanager.entity.PaymentMethod;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;

public record CreateSaleRequest(
    UUID customerId,
    @NotEmpty List<@NotNull @Valid SaleItemRequest> items,
    @NotNull PaymentMethod paymentMethod,
    @NotNull BigDecimal paidAmount
) {}