package com.businessmanager.util;

import com.businessmanager.exception.BusinessException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyAmounts {

    private static final BigDecimal MAX_AMOUNT =
            new BigDecimal("99999999999999999.99");

    private MoneyAmounts() {
    }

    public static BigDecimal nonNegative(BigDecimal amount) {

        if (amount == null) {
            throw new BusinessException("Le montant est obligatoire");
        }

        if (amount.signum() < 0) {
            throw new BusinessException("Le montant ne peut pas être négatif");
        }

        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new BusinessException("Le montant est trop élevé");
        }

        try {
            return amount.setScale(2, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new BusinessException(
                    "Le montant doit contenir au maximum deux décimales"
            );
        }
    }
}