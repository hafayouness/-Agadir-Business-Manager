package com.businessmanager.dto.supplier;

import java.math.BigDecimal;
import java.util.UUID;

public record SupplierDto(
    UUID id,
    String companyName,
    String contactName,
    String phone,
    String email,
    String address,
    BigDecimal totalDebt
) {}