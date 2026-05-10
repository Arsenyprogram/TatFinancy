package com.example.TatFinance.controller;

import com.example.TatFinance.entity.User;
import com.example.TatFinance.form.BudgetRequest;
import com.example.TatFinance.service.BudgetService;
import com.example.TatFinance.service.CategoryService;
import com.example.TatFinance.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/budgets")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;
    private final CategoryService categoryService;
    private final UserService userService;

    @GetMapping
    public String list(@AuthenticationPrincipal(expression = "user") User user, Model model) {

        model.addAttribute("budgets", budgetService.getUserBudgets(user));
        return "budgets/list";
    }

    @GetMapping("/create")
    public String createForm(@AuthenticationPrincipal(expression = "user") User user, Model model) {
        model.addAttribute("budgetRequest", new BudgetRequest());
        model.addAttribute("categories", categoryService.getUserCategories(user.getId()));
        return "budgets/create";
    }

    @PostMapping("/create")
    public String create(@AuthenticationPrincipal(expression = "user") User user,
                         @Valid @ModelAttribute("budgetRequest") BudgetRequest request,
                         BindingResult result,
                         Model model) {


        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getUserCategories(user.getId()));
            return "budgets/create";
        }

        budgetService.create(request, user);
        return "redirect:/budgets";
    }

    @PostMapping("/{id}/delete")
    public String delete(@AuthenticationPrincipal(expression = "user") User user,@PathVariable Long id) {
        budgetService.delete(id, user);
        return "redirect:/budgets";
    }
}
