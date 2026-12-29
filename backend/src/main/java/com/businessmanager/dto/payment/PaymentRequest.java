package com.businessmanager.dto.payment;

import com.businessmanager.entity.SettlementMethod;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentRequest(

        @NotNull
        UUID requestId,

        @NotNull
        @DecimalMin(value = "0.01",
                message = "Le montant doit être positif")
        @Digits(integer = 17, fraction = 2)
        BigDecimal amount,

        @NotNull
        SettlementMethod paymentMethod,

        @Size(max = 100)
        String reference,

        @Size(max = 255)
        String note

) {}