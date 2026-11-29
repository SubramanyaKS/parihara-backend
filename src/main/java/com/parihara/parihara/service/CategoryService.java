package com.parihara.parihara.service;

import com.parihara.parihara.dto.CategoryRequestDTO;
import com.parihara.parihara.dto.CategoryResponseDTO;

import java.util.List;
import java.util.UUID;

public interface CategoryService {

    CategoryResponseDTO addCategory(CategoryRequestDTO request);

    List<CategoryResponseDTO> getAllCategory();

    String deleteCategory(UUID categoryId);
}
