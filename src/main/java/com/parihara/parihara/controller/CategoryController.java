package com.parihara.parihara.controller;

import com.parihara.parihara.model.Category;
import com.parihara.parihara.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping("/api/v1/category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping("/admin/add")
    public ResponseEntity<java.util.Map<String, String>> addCategory(@RequestBody Category category) {
        String response = categoryService.addCategory(category);
        return ResponseEntity.status(HttpStatus.CREATED).body(java.util.Map.of("message", response));
    }

    @GetMapping("/all")
    public ResponseEntity<List<Category>> getAllCategory() {
        List<Category> categories = categoryService.getAllCategory();
        return ResponseEntity.ok(categories);
    }

    @DeleteMapping("/admin/{categoryId}")
    public ResponseEntity<java.util.Map<String, String>> deleteCategory(@PathVariable UUID categoryId) {
        String response = categoryService.deleteCategory(categoryId);
        return ResponseEntity.ok(java.util.Map.of("message", response));
    }
}