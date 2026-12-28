package com.businessmanager.dto.stock;

import java.util.UUID;

public record StockAlertDto(
        UUID productId,
        String productName,
        Integer currentStock,
        Integer minimumStock
) {}