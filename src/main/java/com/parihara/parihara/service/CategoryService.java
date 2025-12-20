package com.parihara.parihara.service;

import com.parihara.parihara.model.Category;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface CategoryService {

    String addCategory(Category category);

    List<Category> getAllCategory();

    String deleteCategory(Long categoryId);
}
