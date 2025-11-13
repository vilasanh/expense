package com.sanh.expense;

import com.sanh.expense.models.Category;
import com.sanh.expense.repositories.CategoryRepository;
import com.sanh.expense.services.CategoryService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class TestCategoryService {
    @InjectMocks
    private CategoryService categoryService;

    @Mock
    private CategoryRepository categoryRepository;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }
    @Test
    void testCreateCategory() {
        Category mockCategory = new Category();
        mockCategory.setName("Food");

        when(categoryRepository.findAll()).thenReturn(List.of(mockCategory));
        List<Category> result = categoryService.getAllCategories();
        assertEquals(1, result.size());
        assertEquals("Food", result.get(0).getName());
        verify(categoryRepository,times(1)).findAll();

    }

}
