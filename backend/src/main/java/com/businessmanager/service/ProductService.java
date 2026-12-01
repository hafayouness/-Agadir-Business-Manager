package com.businessmanager.service;

import com.businessmanager.dto.product.ProductDto;
import com.businessmanager.dto.product.ProductRequest;

import java.util.List;
import java.util.UUID;

public interface ProductService {
    List<ProductDto> getAllProducts();
    ProductDto getProductById(UUID id); 
    ProductDto createProduct(ProductRequest request);
    ProductDto updateProduct(UUID id, ProductRequest request); 
    void deleteProduct(UUID id);
}