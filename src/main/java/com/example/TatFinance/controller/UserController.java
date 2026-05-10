package com.example.TatFinance.controller;

import com.example.TatFinance.entity.User;
import com.example.TatFinance.form.UserUpdateRequest;
import com.example.TatFinance.service.UserServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/profile")
public class UserController {

    private final UserServiceImpl userServiceImpl;

    @GetMapping
    public String profile(@AuthenticationPrincipal(expression = "user") User user, Model model) {
        model.addAttribute("user", user);
        return "profile";
    }

    @GetMapping("/edit")
    public String editUser(@AuthenticationPrincipal(expression = "user") User user, Model model){
        model.addAttribute("user", user);
        model.addAttribute("userUpdateRequest", new UserUpdateRequest(
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getBaseCurrencyCode()
        ));
        return "user-edit";
    }

    @PostMapping("/edit")
    public String editUser(@AuthenticationPrincipal(expression = "user") User user,
                           @Valid @ModelAttribute("userUpdateRequest") UserUpdateRequest userUpdateRequest,
                           BindingResult bindingResult,
                           Model model){
        if (bindingResult.hasErrors()) {
            model.addAttribute("user", user);
            return "user-edit";
        }

        userServiceImpl.update(user, userUpdateRequest);
        return "redirect:/profile";
    }
}
