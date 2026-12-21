package com.businessmanager.service;

import com.businessmanager.dto.category.CategoryDto;
import com.businessmanager.dto.category.CategoryRequest;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    List<CategoryDto> getAllCategories();

    CategoryDto getCategoryById(UUID id);

    CategoryDto createCategory(CategoryRequest request);

    CategoryDto updateCategory(
            UUID id, CategoryRequest request
    );

    void deleteCategory(UUID id);
}