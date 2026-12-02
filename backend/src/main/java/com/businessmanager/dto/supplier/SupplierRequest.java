package com.businessmanager.dto.supplier;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record SupplierRequest(
    @NotBlank String companyName,
    String contactName,
    String phone,
    String email,
    String address,
    BigDecimal initialDebt
) {}