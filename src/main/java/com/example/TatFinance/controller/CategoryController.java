package com.example.TatFinance.controller;

import com.example.TatFinance.entity.User;
import com.example.TatFinance.form.CategoryRequest;
import com.example.TatFinance.service.CategoryService;
import com.example.TatFinance.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
@RequestMapping("/categories")
@RequiredArgsConstructor
@Log4j2
public class CategoryController {

    private final CategoryService categoryService;
    private final TransactionService transactionService;

    @GetMapping
    public String findAll(@AuthenticationPrincipal(expression = "user") User user, Model model) {
        model.addAttribute("categories", categoryService.getUserCategories(user.getId()));
        return "categories";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("category", new CategoryRequest());
        return "createCategory";
    }

    @PostMapping("/create")
    public String create(@AuthenticationPrincipal(expression = "user") User user,
                         @Valid @ModelAttribute("category") CategoryRequest categoryRequest,
                         BindingResult bindingResult,
                         @RequestParam("iconFile") MultipartFile file) {
        if (bindingResult.hasErrors()) {
            return "createCategory";
        }

        categoryService.create(categoryRequest, user, file);
        return "redirect:/categories";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, @AuthenticationPrincipal(expression = "user") User user, Model model) {
        model.addAttribute("category", categoryService.getById(id, user));
        model.addAttribute("categoryId", id);
        return "editCategory";
    }

    @PostMapping("/{id}/edit")
    public String edit(@Valid @ModelAttribute("category") CategoryRequest categoryRequest,
                       BindingResult bindingResult,
                       @PathVariable Long id,
                       @AuthenticationPrincipal(expression = "user") User user,
                       Model model,
                       @RequestParam("iconFile") MultipartFile file) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categoryId", id);
            return "editCategory";
        }

        categoryService.update(categoryRequest, id, user, file);
        return "redirect:/categories";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, @AuthenticationPrincipal(expression = "user") User user) {
        categoryService.delete(id, user);
        return "redirect:/categories";
    }

    @GetMapping("/{id}")
    public String getCategory(
            @PathVariable Long id,
            @AuthenticationPrincipal(expression = "user") User user,
            Model model) {

        model.addAttribute("category", categoryService.getById(id, user));

        model.addAttribute("transactions",
                transactionService.getLast30DaysByCategory(id, user.getId())
        );

        return "category";
    }

}
