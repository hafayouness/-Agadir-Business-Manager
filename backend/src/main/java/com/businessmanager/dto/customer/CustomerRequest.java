package com.businessmanager.dto.customer;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record CustomerRequest(
    @NotBlank String fullName,
    String phone,
    String email,
    String address,
    BigDecimal initialDebt 
) {}