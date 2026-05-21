package com.ecm.clot_api.service.impl;

import com.ecm.clot_api.dto.category.CategoryRequest;
import com.ecm.clot_api.dto.category.CategoryResponse;
import com.ecm.clot_api.entity.Category;
import com.ecm.clot_api.mapper.CategoryMapper;
import com.ecm.clot_api.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void createCategoryShouldThrowConflictWhenNameAlreadyExists() {
        CategoryRequest request = new CategoryRequest("Shoes", "image");
        when(categoryRepository.existsByCategoryNameIgnoreCase("Shoes")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.createCategory(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("Category already exists", exception.getReason());
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void updateCategoryShouldThrowNotFoundWhenCategoryDoesNotExist() {
        CategoryRequest request = new CategoryRequest("Updated", "image");
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.updateCategory(99L, request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Category not found", exception.getReason());
        verify(categoryMapper, never()).updateEntityFromRequest(any(), any());
    }

    @Test
    void deleteCategoryShouldThrowNotFoundWhenCategoryDoesNotExist() {
        when(categoryRepository.existsById(123L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> categoryService.deleteCategory(123L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        assertEquals("Category not found", exception.getReason());
        verify(categoryRepository, never()).deleteById(123L);
    }
}
