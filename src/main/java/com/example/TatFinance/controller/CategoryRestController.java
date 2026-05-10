package com.example.TatFinance.controller;

import com.example.TatFinance.dto.CategoryDto;
import com.example.TatFinance.dto.CategoryResponse;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.form.CategoryRequest;
import com.example.TatFinance.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryRestController {

    private final CategoryService categoryService;

    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getCategories(
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        List<CategoryResponse> categories = categoryService.getUserCategories(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategory(
            @PathVariable Long id,
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        return ResponseEntity.ok(toResponse(categoryService.getById(id, user)));
    }

    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(
            @Valid @RequestBody CategoryRequest request,
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        CategoryResponse response = toResponse(categoryService.create(request, user, null));

        return ResponseEntity
                .created(URI.create("/api/categories/" + response.getId()))
                .body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable Long id,
            @Valid @RequestBody CategoryRequest request,
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        return ResponseEntity.ok(toResponse(categoryService.update(request, id, user, null)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(
            @PathVariable Long id,
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        categoryService.delete(id, user);
        return ResponseEntity.noContent().build();
    }

    private CategoryResponse toResponse(CategoryDto category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .type(category.getType())
                .icon(category.getIcon())
                .build();
    }
}
