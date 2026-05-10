package com.example.TatFinance.controller;

import com.example.TatFinance.dto.TransactionDto;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.enums.TransactionType;
import com.example.TatFinance.exception.BusinessException;
import com.example.TatFinance.form.TransactionRequest;
import com.example.TatFinance.service.AccountService;
import com.example.TatFinance.service.AuditLogService;
import com.example.TatFinance.service.CategoryService;
import com.example.TatFinance.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/transactions")
public class TransactionalController {

    private final TransactionService transactionService;
    private final AccountService accountService;
    private final CategoryService categoryService;
    private final AuditLogService auditLogService;

    @GetMapping
    public String transactions(@AuthenticationPrincipal(expression = "user") User user, Model model) {
        model.addAttribute("transactions", transactionService.getUserTransactions(user));
        model.addAttribute("categories", categoryService.getUserCategories(user.getId()));
        return "transactions";
    }

    @GetMapping("/create")
    public String createTransaction(@AuthenticationPrincipal(expression = "user") User user, Model model) {
        model.addAttribute("transactionRequest", new TransactionRequest());
        model.addAttribute("accounts", accountService.findAllByUserIdAndArchivedFalse(user.getId()));
        model.addAttribute("categories", categoryService.getUserCategories(user.getId()));
        return "createTransaction";
    }

    @PostMapping("/create")
    public String createTransaction(
            @AuthenticationPrincipal(expression = "user") User user,
            @Validated(TransactionRequest.OnCreate.class) @ModelAttribute("transactionRequest") TransactionRequest request,
            BindingResult bindingResult,
            @RequestParam(required = false) MultipartFile file,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            logTransactionValidationError("CREATE", null, user, bindingResult, request);
            model.addAttribute("accounts", accountService.findAllByUserIdAndArchivedFalse(user.getId()));
            model.addAttribute("categories", categoryService.getUserCategories(user.getId()));
            return "createTransaction";
        }

        try {
            transactionService.create(request, user, file);
            return "redirect:/transactions";
        } catch (BusinessException | IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("accounts", accountService.findAllByUserIdAndArchivedFalse(user.getId()));
            model.addAttribute("categories", categoryService.getUserCategories(user.getId()));
            return "createTransaction";
        }
    }

    @GetMapping("/{id}")
    public String viewTransaction(
            @PathVariable Long id,
            @AuthenticationPrincipal(expression = "user") User user,
            Model model
    ) {
        model.addAttribute("transaction", transactionService.getByIdAndUser(id, user));
        return "transaction-view";
    }

    @GetMapping("/{id}/edit")
    public String editForm(
            @PathVariable Long id,
            @AuthenticationPrincipal(expression = "user") User user,
            Model model
    ) {
        TransactionDto transaction = transactionService.getByIdAndUser(id, user);

        TransactionRequest request = new TransactionRequest();
        request.setAmount(transaction.getAmountOriginal());
        request.setCategoryId(transaction.getCategoryId());

        model.addAttribute("transaction", transaction);
        model.addAttribute("transactionRequest", request);
        model.addAttribute("categories", categoryService.getUserCategories(user.getId()));

        return "transaction-edit";
    }

    @PostMapping("/{id}/edit")
    public String updateTransaction(
            @PathVariable Long id,
            @AuthenticationPrincipal(expression = "user") User user,
            @Valid @ModelAttribute("transactionRequest") TransactionRequest request,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            logTransactionValidationError("UPDATE", id, user, bindingResult, request);
            model.addAttribute("transaction", transactionService.getByIdAndUser(id, user));
            model.addAttribute("categories", categoryService.getUserCategories(user.getId()));
            return "transaction-edit";
        }

        try {
            transactionService.update(id, request, user);
            return "redirect:/transactions/" + id;
        } catch (BusinessException | IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("transaction", transactionService.getByIdAndUser(id, user));
            model.addAttribute("categories", categoryService.getUserCategories(user.getId()));
            return "transaction-edit";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(
            @PathVariable Long id,
            @AuthenticationPrincipal(expression = "user") User user
    ) {
        transactionService.getByIdAndUser(id, user);
        transactionService.delete(id, user);
        return "redirect:/transactions";
    }

    @GetMapping("/filter")
    @ResponseBody
    public List<TransactionDto> filterTransactions(
            @AuthenticationPrincipal(expression = "user") User user,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo
    ) {
        return transactionService.getFilteredTransactions(user, categoryId, type, dateFrom, dateTo);
    }

    @GetMapping("/chart-data")
    @ResponseBody
    public Map<String, BigDecimal> chartData(
            @AuthenticationPrincipal(expression = "user") User user,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo
    ) {
        return transactionService.getExpenseChartData(user, dateFrom, dateTo);
    }

    private void logTransactionValidationError(String operation, Long entityId, User user, BindingResult bindingResult, TransactionRequest request) {
        auditLogService.log(
                "ERROR",
                "Transaction",
                entityId,
                operation,
                validationMessage(bindingResult),
                user == null ? null : user.getEmail(),
                transactionRequestContext(request),
                null
        );
    }

    private String validationMessage(BindingResult bindingResult) {
        return bindingResult.getFieldErrors()
                .stream()
                .map(this::fieldErrorMessage)
                .reduce((left, right) -> left + "; " + right)
                .orElse("Transaction validation failed");
    }

    private String fieldErrorMessage(FieldError error) {
        return error.getField() + ": " + error.getDefaultMessage();
    }

    private String transactionRequestContext(TransactionRequest request) {
        if (request == null) {
            return "request=null";
        }

        return "title=" + request.getTitle()
                + ", type=" + request.getType()
                + ", amount=" + request.getAmount()
                + ", currencyCode=" + request.getCurrencyCode()
                + ", accountId=" + request.getAccountId()
                + ", categoryId=" + request.getCategoryId()
                + ", transactionDate=" + request.getTransactionDate();
    }
}
