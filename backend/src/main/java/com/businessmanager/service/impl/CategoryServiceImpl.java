package com.businessmanager.service.impl;

import com.businessmanager.dto.category.CategoryDto;
import com.businessmanager.dto.category.CategoryRequest;
import com.businessmanager.entity.Category;
import com.businessmanager.exception.BusinessException;
import com.businessmanager.repository.CategoryRepository;
import com.businessmanager.repository.ProductRepository;
import com.businessmanager.repository.TenantRepository;
import com.businessmanager.security.TenantContext;
import com.businessmanager.service.CategoryService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final TenantRepository tenantRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDto> getAllCategories() {

        UUID tenantId = TenantContext.requireTenantId();

        return categoryRepository
                .findByTenantIdOrderByNameAsc(tenantId)
                .stream()
                .map(this::mapToDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryDto getCategoryById(UUID id) {

        UUID tenantId = TenantContext.requireTenantId();

        return mapToDto(findCategory(id, tenantId));
    }

    @Override
    @Transactional
    public CategoryDto createCategory(CategoryRequest request) {

        UUID tenantId = TenantContext.requireTenantId();

        String name = request.name().trim();

        if (categoryRepository.existsByTenantIdAndNameIgnoreCase(
                tenantId, name)) {

            throw new BusinessException(
                    "Cette catégorie existe déjà"
            );
        }

        Category category = new Category();

        category.setTenant(
                tenantRepository.getReferenceById(tenantId)
        );

        category.setName(name);
        category.setDescription(request.description());

        return mapToDto(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryDto updateCategory(
            UUID id, CategoryRequest request) {

        UUID tenantId = TenantContext.requireTenantId();

        Category category = findCategory(id, tenantId);

        String name = request.name().trim();

        if (categoryRepository
                .existsByTenantIdAndNameIgnoreCaseAndIdNot(
                        tenantId, name, id)) {

            throw new BusinessException(
                    "Cette catégorie existe déjà"
            );
        }

        category.setName(name);
        category.setDescription(request.description());

        return mapToDto(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void deleteCategory(UUID id) {

        UUID tenantId = TenantContext.requireTenantId();

        Category category = findCategory(id, tenantId);

        if (productRepository.existsByTenantIdAndCategoryId(
                tenantId, id)) {

            throw new BusinessException(
                    "Cette catégorie est utilisée par des produits"
            );
        }

        categoryRepository.delete(category);
    }

    private Category findCategory(UUID id, UUID tenantId) {

        return categoryRepository
                .findByIdAndTenantId(id, tenantId)
                .orElseThrow(() ->
                    new BusinessException("Catégorie introuvable")
                );
    }

    private CategoryDto mapToDto(Category category) {

        return new CategoryDto(
                category.getId(),
                category.getName(),
                category.getDescription()
        );
    }
}