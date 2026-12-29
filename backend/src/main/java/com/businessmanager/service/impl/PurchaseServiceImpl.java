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
import com.businessmanager.service.StockService;
import java.util.Comparator;
import com.businessmanager.util.MoneyAmounts;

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

    private final StockService stockService;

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

    BigDecimal paidAmount = MoneyAmounts.nonNegative(
            request.paidAmount()
    );

    Tenant tenant = new Tenant();
    tenant.setId(tenantId);

    Supplier supplier = supplierRepository
            .findByIdAndTenantIdForUpdate(
                    request.supplierId(), tenantId
            )
            .orElseThrow(() ->
                    new BusinessException("Fournisseur introuvable"));

    Purchase purchase = new Purchase();

    purchase.setTenant(tenant);
    purchase.setSupplier(supplier);

    purchase.setReferenceNumber(
            request.referenceNumber() != null
                    && !request.referenceNumber().isBlank()
                    ? request.referenceNumber().trim()
                    : "ACH-" + System.currentTimeMillis()
    );

    if (purchase.getReferenceNumber().length() > 255) {
        throw new BusinessException("Référence trop longue");
    }

    purchase.setTotalAmount(BigDecimal.ZERO);
    purchase.setPaidAmount(paidAmount);
    purchase.setItems(new ArrayList<>());

    BigDecimal total = BigDecimal.ZERO;

    for (var itemReq : request.items().stream()
            .sorted(Comparator.comparing(item -> item.productId()))
            .toList()) {

        if (itemReq.quantity() == null || itemReq.quantity() <= 0) {
            throw new BusinessException("Quantité invalide");
        }

        BigDecimal unitPrice = MoneyAmounts.nonNegative(
                itemReq.unitPrice()
        );

        Product product = stockService.move(
                itemReq.productId(),
                itemReq.quantity(),
                MovementType.PURCHASE,
                purchase.getReferenceNumber()
        );

        BigDecimal lineTotal = MoneyAmounts.nonNegative(
                unitPrice.multiply(
                        BigDecimal.valueOf(itemReq.quantity())
                )
        );

        PurchaseItem item = new PurchaseItem();

        item.setTenant(tenant);
        item.setPurchase(purchase);
        item.setProduct(product);
        item.setQuantity(itemReq.quantity());
        item.setUnitPrice(unitPrice);
        item.setTotalPrice(lineTotal);

        purchase.getItems().add(item);

        total = MoneyAmounts.nonNegative(
                total.add(lineTotal)
        );
    }

    if (paidAmount.compareTo(total) > 0) {

        throw new BusinessException(
                "Le montant payé dépasse le total de l'achat"
        );
    }

    purchase.setTotalAmount(total);

    BigDecimal remainingDebt = total.subtract(paidAmount);

    if (remainingDebt.signum() > 0) {

        BigDecimal oldDebt = MoneyAmounts.nonNegative(
                supplier.getTotalDebt()
        );

        BigDecimal newDebt = MoneyAmounts.nonNegative(
                oldDebt.add(remainingDebt)
        );

        supplier.setTotalDebt(newDebt);
    }

    Purchase savedPurchase = purchaseRepository.save(purchase);

    return mapToDto(savedPurchase);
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

        BigDecimal paid = p.getPaidAmount(); 
        BigDecimal remaining = p.getTotalAmount().subtract(paid);

        return new PurchaseDto(
                p.getId(), p.getReferenceNumber(),
                p.getSupplier().getId(), p.getSupplier().getCompanyName(),
                p.getTotalAmount(), paid, remaining,
                p.getCreatedAt(), itemsDto
        );
    }
}