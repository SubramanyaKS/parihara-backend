package com.parihara.parihara.controller;

import com.parihara.parihara.dto.CategoryRequestDTO;
import com.parihara.parihara.dto.CategoryResponseDTO;
import com.parihara.parihara.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @PostMapping("/admin/add")
    public ResponseEntity<CategoryResponseDTO> addCategory(@Valid @RequestBody CategoryRequestDTO request) {
        CategoryResponseDTO created = categoryService.addCategory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/all")
    public ResponseEntity<List<CategoryResponseDTO>> getAllCategory() {
        return ResponseEntity.ok(categoryService.getAllCategory());
    }

    @DeleteMapping("/admin/{categoryId}")
    public ResponseEntity<Map<String, String>> deleteCategory(@PathVariable UUID categoryId) {
        String response = categoryService.deleteCategory(categoryId);
        return ResponseEntity.ok(Map.of("message", response));
    }
}