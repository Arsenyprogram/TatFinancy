package com.example.TatFinance.service;

import com.example.TatFinance.dto.CategoryDto;
import com.example.TatFinance.entity.Category;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.enums.CategoryType;
import com.example.TatFinance.exception.ResourceNotFoundException;
import com.example.TatFinance.form.CategoryRequest;
import com.example.TatFinance.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final FileStorageService fileStorageService;
    private final AuditLogService auditLogService;

    @Override
    public List<CategoryDto> getUserCategoriesByType(Long userId, CategoryType type) {
        return categoryRepository.findAllByUserIdAndType(userId, type).stream()
                .map(category -> CategoryDto.builder()
                        .id(category.getId())
                        .type(category.getType())
                        .name(category.getName())
                        .icon(category.getIcon())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CategoryDto create(CategoryRequest category, User user, MultipartFile file) {

        String fileName = null;
        if (file != null && !file.isEmpty()) {
            fileName = fileStorageService.save(file);
        }

        Category categoryEntity = Category.builder()
                .name(category.getName())
                .isDefault(false)
                .type(category.getType())
                .user(user)
                .icon(fileName)
                .build();
        Category savedCategory = categoryRepository.save(categoryEntity);
        auditLogService.log(
                "INFO",
                "Category",
                "CREATE",
                "Category created: id=" + savedCategory.getId(),
                user.getEmail(),
                null
        );
        return toDto(savedCategory);
    }

    @Override
    @Transactional
    public CategoryDto update(CategoryRequest categoryRequest, Long categoryId, User user, MultipartFile file) {
        Category category = findByIdAndUser(categoryId, user);

        if (file != null && !file.isEmpty()) {
            String path = fileStorageService.save(file);
            category.setIcon(path);
        }

        category.setName(categoryRequest.getName());
        category.setType(categoryRequest.getType());
        Category savedCategory = categoryRepository.save(category);
        auditLogService.log(
                "INFO",
                "Category",
                "UPDATE",
                "Category updated: id=" + savedCategory.getId(),
                user.getEmail(),
                null
        );
        return toDto(savedCategory);
    }

    @Override
    @Transactional
    public void delete(Long id, User user) {
        Category category = findByIdAndUser(id, user);
        categoryRepository.delete(category);
        auditLogService.log(
                "INFO",
                "Category",
                "DELETE",
                "Category deleted: id=" + category.getId(),
                user.getEmail(),
                null
        );
    }

    @Override
    public CategoryDto getById(Long id, User user) {

        Category category = findByIdAndUser(id, user);

        return toDto(category);
    }

    @Override
    public Category getEntityById(Long id, User user) {
        return findByIdAndUser(id, user);
    }

    @Override
    public List<CategoryDto> getUserCategories(Long userId) {
        return categoryRepository.findAllByUserId(userId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private Category findByIdAndUser(Long id, User user) {
        return categoryRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }

    private CategoryDto toDto(Category category) {
        Long userId = category.getUser() == null ? null : category.getUser().getId();

        return CategoryDto.builder()
                .id(category.getId())
                .type(category.getType())
                .icon(category.getIcon())
                .name(category.getName())
                .userId(userId)
                .build();
    }
}
