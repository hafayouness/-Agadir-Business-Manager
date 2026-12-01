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

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public List<ProductDto> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public ProductDto getProductById(UUID id) {
        Product product = productRepository.findById(id)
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
        product.setCurrentStock(request.currentStock());
        product.setMinimumStock(request.minimumStock());
        product.setActive(true);

        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new BusinessException("Catégorie introuvable"));
            product.setCategory(category);
        }

        productRepository.save(product);
        return mapToDto(product);
    }

    @Override
    @Transactional
    public ProductDto updateProduct(UUID id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Produit introuvable"));

        // Mise à jour des champs
        product.setName(request.name());
        product.setSku(request.sku());
        product.setBarcode(request.barcode());
        product.setSellingPrice(request.sellingPrice());
        product.setPurchasePrice(request.purchasePrice());
        product.setCurrentStock(request.currentStock());
        product.setMinimumStock(request.minimumStock());

        // Mise à jour de la catégorie
        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new BusinessException("Catégorie introuvable"));
            product.setCategory(category);
        } else {
            product.setCategory(null); // Retirer la catégorie si null
        }

        productRepository.save(product);
        return mapToDto(product);
    }

    @Override
    @Transactional
    public void deleteProduct(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Produit introuvable"));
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