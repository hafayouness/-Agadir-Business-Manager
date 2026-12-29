package com.businessmanager.dto.payment;

import com.businessmanager.entity.SettlementMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaymentDto(

        UUID id,
        UUID requestId,
        UUID partyId,
        String partyName,
        BigDecimal amount,
        BigDecimal debtBefore,
        BigDecimal debtAfter,
        SettlementMethod paymentMethod,
        String reference,
        String note,
        LocalDateTime createdAt

) {}