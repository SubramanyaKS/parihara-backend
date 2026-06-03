package com.parihara.parihara.service.impl;

import com.parihara.parihara.exceptions.CategoryExceptions;
import com.parihara.parihara.exceptions.ComplaintExceptions;
import com.parihara.parihara.model.Category;
import com.parihara.parihara.repository.CategoryRepository;
import com.parihara.parihara.service.CategoryService;
import com.parihara.parihara.util.AppConstant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;

    @Override
    public String addCategory(Category category) {

        if (category == null || category.getName() == null || category.getName().isBlank()) {
            log.warn("Attempt to add category with invalid data: {}", category);
            throw new IllegalArgumentException("Category name cannot be empty");
        }

        if (categoryRepository.existsByName(category.getName())) {
            log.warn("Category '{}' already exists", category.getName());
            throw new CategoryExceptions("Category already exists");
        }

        categoryRepository.save(category);

        log.info("Category '{}' added successfully", category.getName());
        return AppConstant.ADDCATEGORYSUCCESS;
    }

    @Override
    public List<Category> getAllCategory() {
        return categoryRepository.findAll();
    }

    @Override
    public String deleteCategory(UUID categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            log.error("Category not found with categoryId={}", categoryId);
            throw new ComplaintExceptions("Category not found with id: " + categoryId);
        }
        categoryRepository.deleteById(categoryId);
        log.info("Category withdrawn successfully categoryId={}", categoryId);

        return String.format("Category with id %s deleted successfully", categoryId);
    }
}
