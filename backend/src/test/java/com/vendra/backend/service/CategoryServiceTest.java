package com.vendra.backend.service;

import com.vendra.backend.entity.Category;
import com.vendra.backend.exception.ResourceNotFoundException;
import com.vendra.backend.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    @Test
    void getCategoryId_shouldThrowNotFoundException_whenCategoryDoesNotExist() {
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> categoryService.getCategoryById(999L));
    }

    @Test
    void getCategoryId_shouldReturnCategory_whenCategoryExists() {
        Category cat= Category.builder().id(1L).name("Phones").slug("phones").build();
        when(categoryRepository.findBySlug("phones")).thenReturn(Optional.of(cat));

        var response=categoryService.getCategoryBySlug("phones");

        assertNotNull(response);
        assertEquals("phones", response.slug());
    }


}
