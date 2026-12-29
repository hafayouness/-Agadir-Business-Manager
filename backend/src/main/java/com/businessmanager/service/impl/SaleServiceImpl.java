package com.businessmanager.service.impl;

import com.businessmanager.dto.sale.CreateSaleRequest;
import com.businessmanager.dto.sale.SaleDto;
import com.businessmanager.dto.sale.SaleItemDto;
import com.businessmanager.entity.*;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.CustomerRepository;
import com.businessmanager.repository.ProductRepository;
import com.businessmanager.repository.SaleRepository;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.SaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.businessmanager.service.StockService;
import java.util.Comparator;
import jakarta.validation.Valid;
import com.businessmanager.util.MoneyAmounts;
import java.util.Comparator;


import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SaleServiceImpl implements SaleService {

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final CustomerRepository customerRepository;
    private final StockService stockService;

    
   @Override
   @Transactional(rollbackFor = Exception.class)
    public SaleDto createSale(CreateSaleRequest request) {

        UUID tenantId = TenantContext.requireTenantId();

        BigDecimal paidAmount = MoneyAmounts.nonNegative(
            request.paidAmount()
        );

        if (request.paymentMethod() == null) {
        throw new BusinessException("Mode de paiement obligatoire");
        }

        if (request.paymentMethod() == PaymentMethod.CREDIT
            && request.customerId() == null) {

            throw new BusinessException(
                "Un client est obligatoire pour une vente à crédit"
          );
        }

        Tenant tenant = new Tenant();
        tenant.setId(tenantId);

        Customer customer = null;

        if (request.customerId() != null) {

        customer = customerRepository
                .findByIdAndTenantIdForUpdate(
                        request.customerId(), tenantId
                )
                .orElseThrow(() ->
                        new BusinessException("Client introuvable"));
        }

        Sale sale = new Sale();

        sale.setTenant(tenant);
        sale.setInvoiceNumber("INV-" + System.currentTimeMillis());
        sale.setPaymentMethod(request.paymentMethod());
        sale.setPaidAmount(paidAmount);
        sale.setTotalAmount(BigDecimal.ZERO);
        sale.setItems(new ArrayList<>());
        sale.setCustomer(customer);

        BigDecimal total = BigDecimal.ZERO;

        for (var itemReq : request.items().stream()
            .sorted(Comparator.comparing(item -> item.productId()))
            .toList()) {

        if (itemReq.quantity() == null || itemReq.quantity() <= 0) {
            throw new BusinessException("Quantité invalide");
        }

        Product product = stockService.move(
                itemReq.productId(),
                -itemReq.quantity(),
                MovementType.SALE,
                sale.getInvoiceNumber()
        );

        BigDecimal unitPrice = MoneyAmounts.nonNegative(
                product.getSellingPrice()
        );

        BigDecimal lineTotal = MoneyAmounts.nonNegative(
                unitPrice.multiply(
                        BigDecimal.valueOf(itemReq.quantity())
                )
        );

        SaleItem saleItem = new SaleItem();

        saleItem.setTenant(tenant);
        saleItem.setSale(sale);
        saleItem.setProduct(product);
        saleItem.setQuantity(itemReq.quantity());
        saleItem.setUnitPrice(unitPrice);
        saleItem.setTotalPrice(lineTotal);

        sale.getItems().add(saleItem);

        total = MoneyAmounts.nonNegative(
                total.add(lineTotal)
        );
        }

    // Paiement au comptant ou par carte

        if (request.paymentMethod() != PaymentMethod.CREDIT
            && paidAmount.compareTo(total) < 0) {

        throw new BusinessException(
                "Montant payé insuffisant. Total : " + total
        );
        }

    

        if (request.paymentMethod() != PaymentMethod.CASH
            && paidAmount.compareTo(total) > 0) {

        throw new BusinessException(
                "Le montant payé dépasse le total de la vente"
        );
        }

    

        if (request.paymentMethod() == PaymentMethod.CREDIT) {

        BigDecimal remainingDebt = total.subtract(paidAmount);

        if (remainingDebt.signum() > 0) {

            BigDecimal oldDebt = MoneyAmounts.nonNegative(
                    customer.getTotalDebt()
            );

            BigDecimal newDebt = MoneyAmounts.nonNegative(
                    oldDebt.add(remainingDebt)
            );

            customer.setTotalDebt(newDebt);
        }
        }

        sale.setTotalAmount(total);

        Sale savedSale = saleRepository.save(sale);

        return mapToDto(savedSale);
    }

    @Override
    public List<SaleDto> getAllSales() {
        UUID tenantId = TenantContext.requireTenantId();
        return saleRepository.findByTenantIdOrderByCreatedAtDesc(tenantId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

   
    @Override
    public SaleDto getSaleById(UUID id) {

        UUID tenantId = TenantContext.requireTenantId();

         Sale sale = saleRepository
            .findByIdAndTenantId(id, tenantId)
            .orElseThrow(() ->
                new BusinessException("Vente introuvable"));

        return mapToDto(sale);
    }

    private SaleDto mapToDto(Sale sale) {
        List<SaleItemDto> itemsDto = sale.getItems().stream()
                .map(item -> new SaleItemDto(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getTotalPrice()
                )).collect(Collectors.toList());

        return new SaleDto(
                sale.getId(), sale.getInvoiceNumber(), sale.getTotalAmount(), sale.getPaidAmount(),
                sale.getPaymentMethod() == PaymentMethod.CASH
                ? sale.getPaidAmount()
                .subtract(sale.getTotalAmount())
                .max(BigDecimal.ZERO)
                : BigDecimal.ZERO, sale.getPaymentMethod(),
                sale.getCreatedAt(), itemsDto
        );
    }
}