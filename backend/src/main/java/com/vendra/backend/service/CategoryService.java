package com.vendra.backend.service;

import com.vendra.backend.dto.category.CategoryRequest;
import com.vendra.backend.dto.category.CategoryResponse;
import com.vendra.backend.entity.Category;
import com.vendra.backend.exception.BadRequestException;
import com.vendra.backend.exception.ResourceNotFoundException;
import com.vendra.backend.repository.CategoryRepository;
import com.vendra.backend.repository.ListingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ListingRepository listingRepository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAllCategories() {
        List<Category> allCategories = categoryRepository.findAll();
        
        Map<Long, List<Category>> childrenByParentId = allCategories.stream()
                .filter(category -> category.getParent() != null)
                .collect(Collectors.groupingBy(category -> category.getParent().getId()));

        return allCategories.stream()
                .filter(category -> category.getParent() == null)
                .map(category -> mapToCategoryResponse(category, childrenByParentId))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        return mapToCategoryResponse(category);
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategoryBySlug(String slug) {
        Category category = categoryRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with slug: " + slug));
        return mapToCategoryResponse(category);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getSubcategories(Long parentId) {
        List<Category> subcategories = categoryRepository.findByParentId(parentId);
        return subcategories.stream()
                .map(this::mapToCategoryResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoryResponse getSubcategoryById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        return mapToCategoryResponse(category);
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest categoryRequest) {
        if (categoryRepository.existsBySlug(categoryRequest.slug())) {
            throw new BadRequestException("Category with slug '" + categoryRequest.slug() + "' already exists.");
        }

        Category parent = null;
        if (categoryRequest.parentId() != null) {
            parent = categoryRepository.findById(categoryRequest.parentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent category not found with id: " + categoryRequest.parentId()));
        }

        Category category = new Category();
        category.setName(categoryRequest.name());
        category.setSlug(categoryRequest.slug());
        category.setDescription(categoryRequest.description());
        category.setIconUrl(categoryRequest.iconUrl());
        category.setParent(parent);

        Category savedCategory = categoryRepository.save(category);

        return mapToCategoryResponse(savedCategory);
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest categoryRequest) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        if (!category.getSlug().equals(categoryRequest.slug())
                && categoryRepository.existsBySlug(categoryRequest.slug())) {
            throw new BadRequestException("Category with slug '" + categoryRequest.slug() + "' already exists.");
        }

        Category parent = null;
        if(categoryRequest.parentId() != null) {
            parent = categoryRepository.findById(categoryRequest.parentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent category not found with id: " + categoryRequest.parentId()));
        }

        Category ancestor=parent;
        while(ancestor!=null){
            if(ancestor.getId().equals(id)){
                throw new BadRequestException("Cannot set a category as its own parent.");
            }
            ancestor=ancestor.getParent();
        }


        category.setName(categoryRequest.name());
        category.setSlug(categoryRequest.slug());
        category.setDescription(categoryRequest.description());
        category.setIconUrl(categoryRequest.iconUrl());
        category.setParent(parent);

        Category updatedCategory = categoryRepository.save(category);

        return mapToCategoryResponse(updatedCategory);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));

        if(!category.getSubcategories().isEmpty()) {
            throw new BadRequestException("Cannot delete category that has subcategories.");
        }

        if (listingRepository.existsByCategoryId(id)) {
            throw new BadRequestException("Cannot delete category that has listings.");
        }

        categoryRepository.delete(category);
    }


    private CategoryResponse mapToCategoryResponse(Category category) {
        List<CategoryResponse> subcategories = (category.getSubcategories() == null)
                ? List.of()
                : category.getSubcategories().stream()
                .map(this::mapToCategoryResponse)
                .collect(Collectors.toList());

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getIconUrl(),
                category.getParent() != null ? category.getParent().getId() : null,
                subcategories
        );
    }

    private CategoryResponse mapToCategoryResponse(
            Category category,
            Map<Long, List<Category>> childrenByParentId) {
        List<CategoryResponse> subcategories = childrenByParentId
                .getOrDefault(category.getId(), List.of())
                .stream()
                .map(child -> mapToCategoryResponse(child, childrenByParentId))
                .collect(Collectors.toList());

        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getSlug(),
                category.getDescription(),
                category.getIconUrl(),
                category.getParent() != null ? category.getParent().getId() : null,
                subcategories
        );
    }
}