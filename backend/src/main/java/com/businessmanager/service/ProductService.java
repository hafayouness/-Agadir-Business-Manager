package com.businessmanager.service;

import com.businessmanager.dto.product.CreateProductRequest;
import com.businessmanager.dto.product.ProductDto;
import java.util.List;
import java.util.UUID;

public interface ProductService {
    List<ProductDto> getAllProducts();
    ProductDto createProduct(CreateProductRequest request);
    void deleteProduct(UUID id);
}