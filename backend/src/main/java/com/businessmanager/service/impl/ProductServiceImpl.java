package com.businessmanager.service.impl;

import com.businessmanager.dto.product.ProductDto;
import com.businessmanager.dto.product.ProductRequest;
import com.businessmanager.entity.Category;
import com.businessmanager.entity.Product;
import com.businessmanager.entity.Tenant;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.CategoryRepository;
import com.businessmanager.repository.ProductRepository;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.businessmanager.entity.MovementType;
import com.businessmanager.service.StockService;
import com.businessmanager.repository.StockMovementRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final StockService stockService;
    private final StockMovementRepository stockMovementRepository;

    @Override
    public List<ProductDto> getAllProducts() {
        UUID tenantId = TenantContext.requireTenantId();
        return productRepository.findByTenantId(tenantId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ProductDto getProductById(UUID id) {
        UUID tenantId = TenantContext.requireTenantId();
        Product product = productRepository.findByIdAndTenantId(id, tenantId)
                .orElseThrow(() -> new BusinessException("Produit introuvable"));
        return mapToDto(product);
    }

    @Override
    @Transactional
    public ProductDto createProduct(ProductRequest request) {
        UUID tenantId = TenantContext.requireTenantId();
        Tenant tenant = new Tenant();
        tenant.setId(tenantId);

        Product product = new Product();
        product.setTenant(tenant);
        product.setName(request.name());
        product.setSku(request.sku());
        product.setBarcode(request.barcode());
        product.setSellingPrice(request.sellingPrice());
        product.setPurchasePrice(request.purchasePrice());
        product.setCurrentStock(0);;
        product.setMinimumStock(request.minimumStock());
        product.setActive(true);

        if (request.categoryId() != null) {
            Category category = categoryRepository.findByIdAndTenantId(request.categoryId(), tenantId).orElseThrow(() ->
            new BusinessException("Catégorie introuvable"));
            product.setCategory(category);
        }

        Product savedProduct = productRepository.save(product);

        if (request.currentStock() > 0) 
        {
           savedProduct = stockService.move(
            savedProduct.getId(),
            request.currentStock(),
            MovementType.INITIAL,
            "Stock initial du produit"
         );
        }

     return mapToDto(savedProduct);
    }

    @Override
    @Transactional
    public ProductDto updateProduct(UUID id, ProductRequest request) {
        UUID tenantId = TenantContext.requireTenantId();
        Product product = productRepository
        .findByIdAndTenantIdForUpdate(id, tenantId)
        .orElseThrow(() ->
                new BusinessException("Produit introuvable"));

        product.setName(request.name());
        product.setSku(request.sku());
        product.setBarcode(request.barcode());
        product.setSellingPrice(request.sellingPrice());
        product.setPurchasePrice(request.purchasePrice());
        product.setMinimumStock(request.minimumStock());

        if (request.categoryId() != null) {
            Category category = categoryRepository.findByIdAndTenantId(
            request.categoryId(), tenantId
            ).orElseThrow(() -> new BusinessException("Catégorie introuvable"));
            product.setCategory(category);
        } else {
            product.setCategory(null);
        }

        productRepository.save(product);
        return mapToDto(product);
    }

    @Override
    @Transactional
    public void deleteProduct(UUID id) {

        UUID tenantId = TenantContext.requireTenantId();

        Product product = productRepository
            .findByIdAndTenantIdForUpdate(id, tenantId)
            .orElseThrow(() ->
                    new BusinessException("Produit introuvable"));

        if (stockMovementRepository.existsByTenantIdAndProductId(
            tenantId, id)) {

           throw new BusinessException(
                "Impossible de supprimer un produit ayant un historique de stock"
           );
       }

      productRepository.delete(product);
   }

    private ProductDto mapToDto(Product product) {
        return new ProductDto(
                product.getId(), product.getName(), product.getSku(), product.getBarcode(),
                product.getSellingPrice(), product.getPurchasePrice(), product.getCurrentStock(),
                product.getMinimumStock(),
                product.getCategory() != null ? product.getCategory().getId() : null,
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.isActive()
        );
    }
}