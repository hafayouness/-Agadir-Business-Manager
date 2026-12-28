package com.businessmanager.service;

import com.businessmanager.dto.stock.*;
import com.businessmanager.entity.MovementType;
import com.businessmanager.entity.Product;

import java.util.List;
import java.util.UUID;

public interface StockService {

    StockMovementPageDto getMovements(
            UUID productId,
            int page,
            int size
    );

    StockMovementDto adjustStock(
            StockAdjustmentRequest request
    );

    List<StockAlertDto> getLowStockAlerts();

    Product move(
            UUID productId,
            int quantity,
            MovementType type,
            String reason
    );
}