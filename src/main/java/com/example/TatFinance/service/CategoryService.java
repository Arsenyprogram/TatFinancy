package com.example.TatFinance.service;

import com.example.TatFinance.dto.CategoryDto;
import com.example.TatFinance.entity.Category;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.enums.CategoryType;
import com.example.TatFinance.form.CategoryRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CategoryService {

    CategoryDto create(CategoryRequest category, User user, MultipartFile file);

    CategoryDto update(CategoryRequest category, Long categoryId, User user, MultipartFile file);

    void delete(Long id, User user);

    CategoryDto getById(Long id, User user);

    Category getEntityById(Long id, User user);

    List<CategoryDto> getUserCategories(Long userId);

    List<CategoryDto> getUserCategoriesByType(Long userId, CategoryType type);
}
