package com.sanh.expense.controllers;

import com.sanh.expense.exception.BaseException;
import com.sanh.expense.models.Category;
import com.sanh.expense.models.CategoryType;
import com.sanh.expense.services.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor

public class CategoryController {
    private final CategoryService categoryService;

    @PostMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> createCategory(@RequestBody Category category) throws BaseException {
        return ResponseEntity.ok(categoryService.createCategory(category));
    }

    @GetMapping("/all")
    public ResponseEntity<?> getAllCategories() throws BaseException {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }


    @GetMapping("categoryType/{type}")
    public ResponseEntity<?> getAllCategoriesByType(@PathVariable CategoryType type) throws BaseException {
        return ResponseEntity.ok(categoryService.getAllCategoriesByType(type));
    }
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> updateCategory(@PathVariable String id, @RequestBody Category category) throws BaseException {
        return ResponseEntity.ok(categoryService.updateCategory(id, category));
    }
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> deleteCategory(@PathVariable String id) throws BaseException {
        categoryService.deleteCategory(id);
        return ResponseEntity.ok("Category deleted successfully");
    }
    @GetMapping("/{name}")
    public ResponseEntity<?> getCategoryByName(@PathVariable String name) throws BaseException {
        return ResponseEntity.ok(categoryService.getCategoryByName(name));
    }

}
