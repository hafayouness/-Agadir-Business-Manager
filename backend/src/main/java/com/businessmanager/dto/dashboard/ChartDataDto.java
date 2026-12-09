package com.businessmanager.dto.dashboard;

import java.math.BigDecimal;

public record ChartDataDto(
    String label, 
    BigDecimal value
) {}