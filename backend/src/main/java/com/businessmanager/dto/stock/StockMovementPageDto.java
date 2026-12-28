package com.businessmanager.dto.stock;

import java.util.List;

public record StockMovementPageDto(
        List<StockMovementDto> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {}