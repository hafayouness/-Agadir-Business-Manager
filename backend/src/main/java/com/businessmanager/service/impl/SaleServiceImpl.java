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
        Tenant tenant = new Tenant();
        tenant.setId(tenantId);

        Sale sale = new Sale();
        sale.setTenant(tenant);
        sale.setInvoiceNumber("INV-" + System.currentTimeMillis());
        sale.setPaymentMethod(request.paymentMethod());
        sale.setPaidAmount(request.paidAmount());
        sale.setTotalAmount(BigDecimal.ZERO);
        sale.setItems(new ArrayList<>());

        if (request.customerId() != null) {
           Customer customer = customerRepository.findByIdAndTenantId(request.customerId(), tenantId).orElseThrow(() ->
            new BusinessException("Client introuvable"));
            sale.setCustomer(customer);
        }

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

        BigDecimal lineTotal = product.getSellingPrice()
            .multiply(BigDecimal.valueOf(itemReq.quantity()));

        SaleItem saleItem = new SaleItem();

        saleItem.setTenant(tenant);
        saleItem.setSale(sale);
        saleItem.setProduct(product);
        saleItem.setQuantity(itemReq.quantity());
        saleItem.setUnitPrice(product.getSellingPrice());
        saleItem.setTotalPrice(lineTotal);

        sale.getItems().add(saleItem);

        total = total.add(lineTotal);
    }

        if (request.paidAmount().compareTo(total) < 0 && request.paymentMethod() != PaymentMethod.CREDIT) {
            throw new BusinessException("Montant payé insuffisant. Total : " + total);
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
                sale.getPaidAmount().subtract(sale.getTotalAmount()), sale.getPaymentMethod(),
                sale.getCreatedAt(), itemsDto
        );
    }
}