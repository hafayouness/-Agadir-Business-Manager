package com.businessmanager.service.impl;

import com.businessmanager.dto.stock.*;
import com.businessmanager.entity.*;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.ProductRepository;
import com.businessmanager.repository.StockMovementRepository;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.StockService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {

    private final ProductRepository productRepository;
    private final StockMovementRepository stockMovementRepository;

    @Override
    @Transactional(readOnly = true)
    public StockMovementPageDto getMovements(
            UUID productId, int page, int size) {

        UUID tenantId = TenantContext.requireTenantId();

        if (page < 0 || size < 1 || size > 100) {
            throw new BusinessException("Pagination invalide");
        }

        PageRequest pageable = PageRequest.of(page, size);

        Page<StockMovement> result;

        if (productId == null) {
            result = stockMovementRepository
                    .findByTenantIdOrderByCreatedAtDescIdDesc(
                            tenantId, pageable
                    );
        } else {
            productRepository.findByIdAndTenantId(productId, tenantId)
                    .orElseThrow(() ->
                            new BusinessException("Produit introuvable"));

            result = stockMovementRepository
                    .findByTenantIdAndProductIdOrderByCreatedAtDescIdDesc(
                            tenantId, productId, pageable
                    );
        }

        return new StockMovementPageDto(
                result.getContent().stream()
                        .map(this::mapToDto)
                        .toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    @Override
    @Transactional
    public StockMovementDto adjustStock(
            StockAdjustmentRequest request) {

        Product product = getProductForUpdate(request.productId());

        if (request.expectedStock() == null
                || request.countedStock() == null
                || request.expectedStock() < 0
                || request.countedStock() < 0
                || request.reason() == null
                || request.reason().isBlank()
                || request.reason().length() > 255) {
            throw new BusinessException("Ajustement invalide");
        }

        if (!product.getCurrentStock().equals(request.expectedStock())) {
            throw new BusinessException(
                    "Le stock a changé. Actualisez le produit et vérifiez l'inventaire."
            );
        }

        int difference = request.countedStock()
                - product.getCurrentStock();

        if (difference == 0) {
            throw new BusinessException(
                    "Aucun ajustement nécessaire"
            );
        }

        StockMovement movement = applyMovement(
                product,
                difference,
                MovementType.ADJUSTMENT,
                request.reason().trim()
        );

        return mapToDto(movement);
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public Product move(
            UUID productId,
            int quantity,
            MovementType type,
            String reason) {

        Product product = getProductForUpdate(productId);

        applyMovement(product, quantity, type, reason);

        return product;
    }

    private Product getProductForUpdate(UUID productId) {

        UUID tenantId = TenantContext.requireTenantId();

        return productRepository
                .findByIdAndTenantIdForUpdate(productId, tenantId)
                .orElseThrow(() ->
                        new BusinessException("Produit introuvable"));
    }

    private StockMovement applyMovement(
            Product product,
            int quantity,
            MovementType type,
            String reason) {

        if (!product.isActive()) {
            throw new BusinessException("Produit inactif");
        }

        if (quantity == 0 || type == null) {
            throw new BusinessException("Mouvement invalide");
        }

        if ((type == MovementType.INITIAL
                || type == MovementType.PURCHASE) && quantity < 0) {
            throw new BusinessException("Entrée de stock invalide");
        }

        if (type == MovementType.SALE && quantity > 0) {
            throw new BusinessException("Sortie de stock invalide");
        }

        int stockBefore = product.getCurrentStock();

        if (type == MovementType.INITIAL && stockBefore != 0) {
            throw new BusinessException("Stock initial déjà défini");
        }

        long nextStock = (long) stockBefore + quantity;

        if (nextStock < 0) {
            throw new BusinessException(
                    "Stock insuffisant pour : " + product.getName()
            );
        }

        if (nextStock > Integer.MAX_VALUE) {
            throw new BusinessException("Quantité de stock trop élevée");
        }

        int stockAfter = (int) nextStock;

        product.setCurrentStock(stockAfter);

        StockMovement movement = StockMovement.builder()
                .product(product)
                .quantity(quantity)
                .type(type)
                .reason(reason)
                .stockBefore(stockBefore)
                .stockAfter(stockAfter)
                .build();

        movement.setTenant(product.getTenant());

        return stockMovementRepository.save(movement);
    }

    @Override
    @Transactional(readOnly = true)
    public List<StockAlertDto> getLowStockAlerts() {

        UUID tenantId = TenantContext.requireTenantId();

        return productRepository.findLowStockProducts(tenantId)
                .stream()
                .map(product -> new StockAlertDto(
                        product.getId(),
                        product.getName(),
                        product.getCurrentStock(),
                        product.getMinimumStock()
                ))
                .toList();
    }

    private StockMovementDto mapToDto(StockMovement movement) {

        return new StockMovementDto(
                movement.getId(),
                movement.getProduct().getId(),
                movement.getProduct().getName(),
                movement.getType(),
                movement.getQuantity(),
                movement.getStockBefore(),
                movement.getStockAfter(),
                movement.getReason(),
                movement.getCreatedAt()
        );
    }
}