package com.businessmanager.service.impl;

import com.businessmanager.dto.purchase.CreatePurchaseRequest;
import com.businessmanager.dto.purchase.PurchaseDto;
import com.businessmanager.dto.purchase.PurchaseItemDto;
import com.businessmanager.entity.*;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.ProductRepository;
import com.businessmanager.repository.PurchaseRepository;
import com.businessmanager.repository.SupplierRepository;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.PurchaseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PurchaseServiceImpl implements PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    @Override
    public List<PurchaseDto> getAll() {
        UUID tenantId = TenantContext.requireTenantId();
        return purchaseRepository.findByTenantIdOrderByCreatedAtDesc(tenantId)
                .stream().map(this::mapToDto).collect(Collectors.toList());
    }

    @Override
    public PurchaseDto getById(UUID id) {
        UUID tenantId = TenantContext.requireTenantId();
        Purchase purchase = purchaseRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new BusinessException("Achat introuvable"));
        return mapToDto(purchase);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseDto create(CreatePurchaseRequest request) {
        UUID tenantId = TenantContext.requireTenantId();
        Tenant tenant = new Tenant(); tenant.setId(tenantId);

        Supplier supplier = supplierRepository.findByIdAndTenantId(request.supplierId(), tenantId)
                .orElseThrow(() -> new BusinessException("Fournisseur introuvable"));

        // 1. Créer l'achat (en-tête)
        Purchase purchase = new Purchase();
        purchase.setTenant(tenant);
        purchase.setSupplier(supplier);
        purchase.setReferenceNumber(request.referenceNumber() != null ? request.referenceNumber() : "ACH-" + System.currentTimeMillis());
        purchase.setTotalAmount(BigDecimal.ZERO);
        purchase.setItems(new ArrayList<>());

        BigDecimal total = BigDecimal.ZERO;

        // 2. Ajouter chaque produit (et augmenter le stock)
        for (var itemReq : request.items()) {
            Product product = productRepository.findByIdAndTenantId(itemReq.productId(), tenantId)
                    .orElseThrow(() -> new BusinessException("Produit introuvable"));

            // 👇 Augmentation automatique du stock
            product.setCurrentStock(product.getCurrentStock() + itemReq.quantity());
            productRepository.save(product);

            BigDecimal lineTotal = itemReq.unitPrice().multiply(BigDecimal.valueOf(itemReq.quantity()));

            PurchaseItem item = new PurchaseItem();
            item.setTenant(tenant);
            item.setPurchase(purchase);
            item.setProduct(product);
            item.setQuantity(itemReq.quantity());
            item.setUnitPrice(itemReq.unitPrice());
            item.setTotalPrice(lineTotal);

            purchase.getItems().add(item);
            total = total.add(lineTotal);
        }

        purchase.setTotalAmount(total);

        // 3. Mettre à jour la dette du fournisseur (si achat non totalement payé)
        BigDecimal remaining = total.subtract(request.paidAmount());
        if (remaining.compareTo(BigDecimal.ZERO) > 0) {
            supplier.setTotalDebt(supplier.getTotalDebt().add(remaining));
            supplierRepository.save(supplier);
        }

        purchaseRepository.save(purchase);
        return mapToDto(purchase);
    }

    private PurchaseDto mapToDto(Purchase p) {
        List<PurchaseItemDto> itemsDto = p.getItems().stream()
                .map(item -> new PurchaseItemDto(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getTotalPrice()
                )).collect(Collectors.toList());

        // Le paidAmount est calculé via la différence (simplification).
        // En production, on ajouterait un champ paidAmount dans l'entité Purchase.
        BigDecimal paid = BigDecimal.ZERO; // On le met à 0 par défaut ici, à améliorer
        BigDecimal remaining = p.getTotalAmount().subtract(paid);

        return new PurchaseDto(
                p.getId(), p.getReferenceNumber(),
                p.getSupplier().getId(), p.getSupplier().getCompanyName(),
                p.getTotalAmount(), paid, remaining,
                p.getCreatedAt(), itemsDto
        );
    }
}