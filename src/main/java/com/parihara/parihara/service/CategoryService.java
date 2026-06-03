package com.parihara.parihara.service;

import com.parihara.parihara.model.Category;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public interface CategoryService {

    String addCategory(Category category);

    List<Category> getAllCategory();

    String deleteCategory(UUID categoryId);
}
