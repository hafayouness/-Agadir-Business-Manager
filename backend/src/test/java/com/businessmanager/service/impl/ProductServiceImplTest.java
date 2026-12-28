package com.businessmanager.service.impl;

import com.businessmanager.dto.product.ProductRequest;
import com.businessmanager.entity.Product;
import com.businessmanager.entity.Tenant;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.CategoryRepository;
import com.businessmanager.repository.ProductRepository;
import com.businessmanager.repository.StockMovementRepository;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.StockService;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private StockMovementRepository stockMovementRepository;

    @Mock
    private StockService stockService;

    @InjectMocks
    private ProductServiceImpl productService;

    private UUID tenantA;
    private UUID categoryId;

    @BeforeEach
    void setUp() {

        tenantA = UUID.randomUUID();
        categoryId = UUID.randomUUID();

        TenantContext.setTenantId(tenantA);
    }

    @AfterEach
    void tearDown() {
        TenantContext.clear();
    }

    @Test
    void shouldRejectProductFromAnotherTenant() {

        UUID productId = UUID.randomUUID();

        when(productRepository.findByIdAndTenantId(
                productId, tenantA))
                .thenReturn(Optional.empty());

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> productService.getProductById(productId)
        );

        assertEquals(
                "Produit introuvable",
                exception.getMessage()
        );

        verify(productRepository)
                .findByIdAndTenantId(productId, tenantA);

        verifyNoInteractions(stockService);
    }

    @Test
    void shouldRejectForeignCategoryOnCreation() {

        ProductRequest request = createRequest();

        when(categoryRepository.findByIdAndTenantId(
                categoryId, tenantA))
                .thenReturn(Optional.empty());

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> productService.createProduct(request)
        );

        assertEquals(
                "Catégorie introuvable",
                exception.getMessage()
        );

        verify(categoryRepository)
                .findByIdAndTenantId(categoryId, tenantA);

        verify(productRepository, never())
                .save(any(Product.class));

        verifyNoInteractions(stockService);
    }

    @Test
    void shouldRejectForeignCategoryOnUpdate() {

        UUID productId = UUID.randomUUID();

        Tenant tenant = new Tenant();
        tenant.setId(tenantA);

        Product product = new Product();
        product.setId(productId);
        product.setTenant(tenant);
        product.setName("Produit test");
        product.setCurrentStock(20);
        product.setActive(true);

        when(productRepository.findByIdAndTenantIdForUpdate(
                productId, tenantA))
                .thenReturn(Optional.of(product));

        when(categoryRepository.findByIdAndTenantId(
                categoryId, tenantA))
                .thenReturn(Optional.empty());

        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> productService.updateProduct(
                        productId, createRequest()
                )
        );

        assertEquals(
                "Catégorie introuvable",
                exception.getMessage()
        );

        verify(productRepository)
                .findByIdAndTenantIdForUpdate(
                        productId, tenantA
                );

        verify(categoryRepository)
                .findByIdAndTenantId(categoryId, tenantA);

        verify(productRepository, never())
                .save(any(Product.class));

        verifyNoInteractions(stockService);
    }

    private ProductRequest createRequest() {

        return new ProductRequest(
                "Produit Test",
                "SKU-001",
                "123456789",
                BigDecimal.valueOf(100),
                BigDecimal.valueOf(70),
                20,
                5,
                categoryId
        );
    }
}