package com.example.TatFinance.controller;

import com.example.TatFinance.enums.Role;
import com.example.TatFinance.service.AdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("usersCount", adminService.getUsersCount());
        model.addAttribute("transactionsCount", adminService.getTransactionsCount());
        model.addAttribute("logsCount", adminService.getLogsCount());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    public String users(Model model) {
        model.addAttribute("users", adminService.getAllUsers());
        model.addAttribute("roles", Role.values());
        return "admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        adminService.deleteUser(id);
        redirectAttributes.addFlashAttribute("success", "Пользователь удалён");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id,
                             @RequestParam Role role,
                             RedirectAttributes redirectAttributes) {
        adminService.changeRole(id, role);
        redirectAttributes.addFlashAttribute("success", "Роль пользователя обновлена");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/toggle")
    public String toggleUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        adminService.toggleUserEnabled(id);
        redirectAttributes.addFlashAttribute("success", "Статус пользователя обновлён");
        return "redirect:/admin/users";
    }

    @GetMapping("/logs")
    public String logs(@RequestParam(required = false) String level,
                       @RequestParam(required = false) String entityName,
                       @RequestParam(required = false) String username,
                       Model model) {
        model.addAttribute("logs", adminService.getLogsFiltered(level, entityName, username));
        model.addAttribute("level", level);
        model.addAttribute("entityName", entityName);
        model.addAttribute("username", username);
        return "admin/logs";
    }
}
