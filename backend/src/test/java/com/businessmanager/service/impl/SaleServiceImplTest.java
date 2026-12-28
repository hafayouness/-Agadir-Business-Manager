package com.businessmanager.service.impl;

import com.businessmanager.dto.sale.CreateSaleRequest;
import com.businessmanager.dto.sale.SaleItemRequest;
import com.businessmanager.entity.PaymentMethod;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.CustomerRepository;
import com.businessmanager.repository.SaleRepository;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.StockService;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SaleServiceImplTest {

    @Mock
    private SaleRepository saleRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private StockService stockService;

    @InjectMocks
    private SaleServiceImpl saleService;

    private UUID tenantA;

    @BeforeEach
    void setUp() {
        tenantA = UUID.randomUUID();
        TenantContext.setTenantId(tenantA);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldRejectSaleFromAnotherTenant() {

        UUID saleId = UUID.randomUUID();

        when(saleRepository.findByIdAndTenantId(
                saleId, tenantA))
                .thenReturn(Optional.empty());

        assertThrows(
                BusinessException.class,
                () -> saleService.getSaleById(saleId)
        );

        verify(saleRepository)
                .findByIdAndTenantId(saleId, tenantA);

        verify(saleRepository, never())
                .findById(saleId);

        verifyNoInteractions(stockService);
    }

    @Test
    void shouldRejectCustomerFromAnotherTenant() {

        UUID customerId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();

        CreateSaleRequest request = new CreateSaleRequest(
                customerId,
                List.of(new SaleItemRequest(productId, 1)),
                PaymentMethod.CASH,
                BigDecimal.valueOf(100)
        );

        when(customerRepository.findByIdAndTenantId(
                customerId, tenantA))
                .thenReturn(Optional.empty());

        assertThrows(
                BusinessException.class,
                () -> saleService.createSale(request)
        );

        verify(customerRepository)
                .findByIdAndTenantId(customerId, tenantA);

        verifyNoInteractions(stockService, saleRepository);
    }
}