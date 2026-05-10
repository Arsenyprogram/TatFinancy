package com.example.TatFinance.controller;

import com.example.TatFinance.form.RegisterRequest;
import com.example.TatFinance.service.AuthServiceImpl;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthServiceImpl authServiceImpl;

    @GetMapping
    public String index(){
        return "index";
    }

    @GetMapping("/signUp")
    public String signUp(Model model) {
        model.addAttribute("UserRegistration", new RegisterRequest());
        return "signUp";
    }

    @PostMapping("/signUp")
    public String signUp(@Valid @ModelAttribute("UserRegistration") RegisterRequest registerRequest,
                         BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "signUp";
        }

        authServiceImpl.registration(registerRequest);
        return "redirect:/signIn";
    }

    @GetMapping("/signIn")
    public String signIn() {
        return "signIn";
    }

}
