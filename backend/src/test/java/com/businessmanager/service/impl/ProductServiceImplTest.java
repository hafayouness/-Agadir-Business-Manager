package com.businessmanager.service.impl;

import com.businessmanager.dto.product.ProductRequest;
import com.businessmanager.entity.Product;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.CategoryRepository;
import com.businessmanager.repository.ProductRepository;
import com.businessmanager.security.TenantContext;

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

        assertThrows(
                BusinessException.class,
                () -> productService.getProductById(productId)
        );

        verify(productRepository)
                .findByIdAndTenantId(productId, tenantA);
    }

    @Test
    void shouldRejectForeignCategoryOnCreation() {

        ProductRequest request = createRequest();

        when(categoryRepository.findByIdAndTenantId(
                categoryId, tenantA))
                .thenReturn(Optional.empty());

        assertThrows(
                BusinessException.class,
                () -> productService.createProduct(request)
        );

        verify(productRepository, never())
                .save(any(Product.class));
    }

    @Test
    void shouldRejectForeignCategoryOnUpdate() {

    UUID productId = UUID.randomUUID();

    Product product = new Product();

    when(productRepository.findByIdAndTenantId(
            productId, tenantA))
            .thenReturn(Optional.of(product));

    when(categoryRepository.findByIdAndTenantId(
            categoryId, tenantA))
            .thenReturn(Optional.empty());

    BusinessException exception = assertThrows(
            BusinessException.class,
            () -> productService.updateProduct(
                    productId, createRequest())
    );

    assertEquals(
            "Catégorie introuvable",
            exception.getMessage()
    );

    verify(productRepository)
            .findByIdAndTenantId(productId, tenantA);

    verify(categoryRepository)
            .findByIdAndTenantId(categoryId, tenantA);

    verify(productRepository, never())
            .save(any(Product.class));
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