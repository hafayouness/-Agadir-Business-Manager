package com.businessmanager.service.impl;

import com.businessmanager.dto.stock.StockAdjustmentRequest;
import com.businessmanager.entity.*;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.ProductRepository;
import com.businessmanager.repository.StockMovementRepository;
import com.businessmanager.security.TenantContext;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StockServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @InjectMocks
    private StockServiceImpl stockService;

    private UUID tenantId;
    private UUID productId;
    private Product product;

    @BeforeEach
    void setUp() {

        tenantId = UUID.randomUUID();
        productId = UUID.randomUUID();

        TenantContext.setTenantId(tenantId);

        Tenant tenant = new Tenant();
        tenant.setId(tenantId);

        product = new Product();
        product.setId(productId);
        product.setTenant(tenant);
        product.setName("Huile 1L");
        product.setCurrentStock(20);
        product.setActive(true);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldDecreaseStockAfterSale() {

        when(productRepository.findByIdAndTenantIdForUpdate(
                productId, tenantId
        )).thenReturn(Optional.of(product));

        stockService.move(
                productId, -5, MovementType.SALE, "INV-001"
        );

        assertEquals(15, product.getCurrentStock());

        ArgumentCaptor<StockMovement> captor =
                ArgumentCaptor.forClass(StockMovement.class);

        verify(stockMovementRepository).save(captor.capture());

        StockMovement movement = captor.getValue();

        assertEquals(20, movement.getStockBefore());
        assertEquals(15, movement.getStockAfter());
        assertEquals(-5, movement.getQuantity());
        assertEquals(tenantId, movement.getTenant().getId());
    }

    @Test
    void shouldIncreaseStockAfterPurchase() {

        when(productRepository.findByIdAndTenantIdForUpdate(
                productId, tenantId
        )).thenReturn(Optional.of(product));

        stockService.move(
                productId, 10, MovementType.PURCHASE, "ACH-001"
        );

        assertEquals(30, product.getCurrentStock());

        verify(stockMovementRepository)
                .save(any(StockMovement.class));
    }

    @Test
    void shouldRejectInsufficientStock() {

        when(productRepository.findByIdAndTenantIdForUpdate(
                productId, tenantId
        )).thenReturn(Optional.of(product));

        assertThrows(BusinessException.class, () ->
                stockService.move(
                        productId, -30, MovementType.SALE, "INV-002"
                )
        );

        assertEquals(20, product.getCurrentStock());

        verifyNoInteractions(stockMovementRepository);
    }

    @Test
    void shouldRejectForeignProduct() {

        when(productRepository.findByIdAndTenantIdForUpdate(
                productId, tenantId
        )).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () ->
                stockService.move(
                        productId, 10, MovementType.PURCHASE, "ACH-002"
                )
        );

        verifyNoInteractions(stockMovementRepository);
    }

    @Test
    void shouldAdjustStock() {

        when(productRepository.findByIdAndTenantIdForUpdate(
                productId, tenantId
        )).thenReturn(Optional.of(product));

        when(stockMovementRepository.save(any(StockMovement.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var request = new StockAdjustmentRequest(
                productId, 20, 17, "Produits endommagés"
        );

        var result = stockService.adjustStock(request);

        assertEquals(17, product.getCurrentStock());
        assertEquals(-3, result.quantity());
        assertEquals(MovementType.ADJUSTMENT, result.type());
    }

    @Test
    void shouldRejectStaleAdjustment() {

        when(productRepository.findByIdAndTenantIdForUpdate(
                productId, tenantId
        )).thenReturn(Optional.of(product));

        var request = new StockAdjustmentRequest(
                productId, 25, 17, "Inventaire"
        );

        assertThrows(BusinessException.class, () ->
                stockService.adjustStock(request)
        );

        assertEquals(20, product.getCurrentStock());

        verifyNoInteractions(stockMovementRepository);
    }
}