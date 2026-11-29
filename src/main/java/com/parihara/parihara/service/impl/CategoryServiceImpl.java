package com.parihara.parihara.service.impl;

import com.parihara.parihara.dto.CategoryRequestDTO;
import com.parihara.parihara.dto.CategoryResponseDTO;
import com.parihara.parihara.exceptions.CategoryExceptions;
import com.parihara.parihara.model.Category;
import com.parihara.parihara.model.Department;
import com.parihara.parihara.repository.CategoryRepository;
import com.parihara.parihara.repository.DepartmentRepository;
import com.parihara.parihara.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;
    private final DepartmentRepository departmentRepository;

    @Override
    @Transactional
    public CategoryResponseDTO addCategory(CategoryRequestDTO request) {
        if (request == null || request.getName() == null || request.getName().isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty");
        }

        String trimmedName = request.getName().trim();
        if (categoryRepository.existsByName(trimmedName)) {
            log.warn("Category '{}' already exists", trimmedName);
            throw new CategoryExceptions("Category already exists");
        }

        Department department = null;
        if (request.getDepartmentId() != null) {
            department = departmentRepository.findById(request.getDepartmentId())
                    .orElseThrow(() -> new IllegalArgumentException("Department not found with id: " + request.getDepartmentId()));
        }

        Category category = Category.builder()
                .name(trimmedName)
                .icon(request.getIcon())
                .defaultSlaHours(request.getDefaultSlaHours() != null ? request.getDefaultSlaHours() : 72)
                .department(department)
                .build();

        Category saved = categoryRepository.save(category);
        log.info("Category '{}' added successfully", saved.getName());
        return toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponseDTO> getAllCategory() {
        return categoryRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public String deleteCategory(UUID categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            log.error("Category not found with categoryId={}", categoryId);
            throw new CategoryExceptions("Category not found with id: " + categoryId);
        }
        categoryRepository.deleteById(categoryId);
        log.info("Category deleted successfully categoryId={}", categoryId);
        return String.format("Category with id %s deleted successfully", categoryId);
    }

    private CategoryResponseDTO toDTO(Category category) {
        return CategoryResponseDTO.builder()
                .categoryId(category.getCategoryId())
                .name(category.getName())
                .icon(category.getIcon())
                .defaultSlaHours(category.getDefaultSlaHours())
                .departmentId(category.getDepartment() != null ? category.getDepartment().getId() : null)
                .departmentName(category.getDepartment() != null ? category.getDepartment().getName() : null)
                .build();
    }
}
