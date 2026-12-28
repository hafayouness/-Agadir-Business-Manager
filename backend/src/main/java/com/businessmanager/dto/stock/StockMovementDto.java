package com.businessmanager.dto.stock;

import com.businessmanager.entity.MovementType;
import java.time.LocalDateTime;
import java.util.UUID;

public record StockMovementDto(
        UUID id,
        UUID productId,
        String productName,
        MovementType type,
        Integer quantity,
        Integer stockBefore,
        Integer stockAfter,
        String reason,
        LocalDateTime createdAt
) {}