package com.example.TatFinance.controller;

import com.example.TatFinance.dto.AccountDto;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.form.AccountRequest;
import com.example.TatFinance.form.AccountUpdateRequest;
import com.example.TatFinance.service.AccountService;
import com.example.TatFinance.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;
    private final TransactionService transactionService;

    @GetMapping
    public String getAccounts(@AuthenticationPrincipal(expression = "user") User user, Model model) {
        model.addAttribute("accounts", accountService.findAllByUserIdAndArchivedFalse(user.getId()));
        return "accounts";
    }

    @GetMapping("/create")
    public String createAccount(Model model) {
        model.addAttribute("accountRequest", new AccountRequest());
        return "createAccount";
    }

    @PostMapping("/create")
    public String createAccount(@AuthenticationPrincipal(expression = "user") User user,
                                @Valid @ModelAttribute("accountRequest") AccountRequest accountRequest,
                                BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "createAccount";
        }

        accountService.create(user, accountRequest);
        return "redirect:/accounts";
    }

    @GetMapping("/{id}")
    public String getAccount(@PathVariable Long id, @AuthenticationPrincipal(expression = "user") User user, Model model) {
        model.addAttribute("account", accountService.getById(id, user));
        model.addAttribute("transactions",
                transactionService.getLast10ByAccountId(id, user)
        );
        return "account";
    }

    @GetMapping("/{id}/edit")
    public String editAccount(@PathVariable Long id, @AuthenticationPrincipal(expression = "user") User user, Model model) {
        AccountDto account = accountService.getById(id, user);
        model.addAttribute("account", account);
        model.addAttribute("accountUpdateRequest", new AccountUpdateRequest(
                account.getName(),
                account.getDescription(),
                account.getCurrencyCode()
        ));
        return "editAccount";
    }

    @PostMapping("/{id}/edit")
    public String editAccount(@PathVariable Long id,
                              @AuthenticationPrincipal(expression = "user") User user,
                              @Valid @ModelAttribute("accountUpdateRequest") AccountUpdateRequest accountUpdateRequest,
                              BindingResult bindingResult,
                              Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("account", accountService.getById(id, user));
            return "editAccount";
        }

        accountService.update(accountUpdateRequest, id, user);
        return "redirect:/accounts";
    }

    @GetMapping("/{id}/archive")
    public String archiveAccount(@PathVariable Long id, @AuthenticationPrincipal(expression = "user") User user, Model model) {
        model.addAttribute("account", accountService.getById(id, user));
        return "archiveAccount";
    }

    @PostMapping("/{id}/archive")
    public String archiveAccount(@PathVariable Long id, @AuthenticationPrincipal(expression = "user") User user) {
        accountService.archive(id, user);
        return "redirect:/accounts";
    }

    @PostMapping("{id}/delete")
    public String deleteAccount(@PathVariable Long id, @AuthenticationPrincipal(expression = "user") User user) {
        accountService.delete(id, user);
        return "redirect:/accounts";
    }

    @GetMapping("/archive")
    public String archiveAccounts(@AuthenticationPrincipal(expression = "user") User user,Model model) {
        model.addAttribute("archiveAccounts", accountService.findAllByUserIdAndArchivedTrue(user.getId()));
        return "archiveAccounts";
    }





}
