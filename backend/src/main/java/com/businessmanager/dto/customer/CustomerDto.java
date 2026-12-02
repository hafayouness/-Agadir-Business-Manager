package com.businessmanager.dto.customer;

import java.math.BigDecimal;
import java.util.UUID;

public record CustomerDto(
    UUID id,
    String fullName,
    String phone,
    String email,
    String address,
    BigDecimal totalDebt
) {}