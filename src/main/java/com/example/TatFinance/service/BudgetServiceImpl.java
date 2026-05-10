package com.example.TatFinance.service;

import com.example.TatFinance.dto.BudgetDto;
import com.example.TatFinance.entity.*;
import com.example.TatFinance.enums.TransactionType;
import com.example.TatFinance.exception.ResourceNotFoundException;
import com.example.TatFinance.form.BudgetRequest;
import com.example.TatFinance.repository.BudgetRepository;
import com.example.TatFinance.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;
    private final MailService mailService;
    private final AuditLogService auditLogService;

    @Override
    public BudgetDto create(BudgetRequest request, User user) {

        Set<Category> categories = categoryRepository
                .findAllByIdInAndUserId(request.getCategoryIds(), user.getId());

        Budget budget = Budget.builder()
                .name(request.getName())
                .limitAmount(request.getLimitAmount())
                .currencyCode(request.getCurrencyCode())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .emailNotificationsEnabled(Boolean.TRUE.equals(request.getEmailNotificationsEnabled()))
                .thresholdPercent(request.getThresholdPercent())
                .categories(categories)
                .user(user)
                .build();

        Budget savedBudget = budgetRepository.save(budget);
        auditLogService.log(
                "INFO",
                "Budget",
                "CREATE",
                "Budget created: id=" + savedBudget.getId(),
                user.getEmail(),
                null
        );

        return mapToDto(savedBudget, BigDecimal.ZERO);
    }

    @Override
    public BudgetDto update(Long id, BudgetRequest request, User user) {

        Budget budget = getBudget(id, user);

        Set<Category> categories = categoryRepository
                .findAllByIdInAndUserId(request.getCategoryIds(), user.getId());

        budget.setName(request.getName());
        budget.setLimitAmount(request.getLimitAmount());
        budget.setCurrencyCode(request.getCurrencyCode());
        budget.setStartDate(request.getStartDate());
        budget.setEndDate(request.getEndDate());
        budget.setEmailNotificationsEnabled(Boolean.TRUE.equals(request.getEmailNotificationsEnabled()));
        budget.setThresholdPercent(request.getThresholdPercent());
        budget.setCategories(categories);

        Budget savedBudget = budgetRepository.save(budget);
        auditLogService.log(
                "INFO",
                "Budget",
                "UPDATE",
                "Budget updated: id=" + savedBudget.getId(),
                user.getEmail(),
                null
        );

        return mapToDto(savedBudget, calculateSpent(savedBudget));
    }

    @Override
    public void delete(Long id, User user) {
        Budget budget = getBudget(id, user);
        budgetRepository.delete(budget);
        auditLogService.log(
                "INFO",
                "Budget",
                "DELETE",
                "Budget deleted: id=" + budget.getId(),
                user.getEmail(),
                null
        );
    }

    @Override
    public BudgetDto getById(Long id, User user) {
        Budget budget = getBudget(id, user);
        return mapToDto(budget, calculateSpent(budget));
    }

    @Override
    public List<BudgetDto> getUserBudgets(User user) {
        return budgetRepository.findAllByUserId(user.getId())
                .stream()
                .map(b -> mapToDto(b, calculateSpent(b)))
                .collect(Collectors.toList());
    }

    @Override
    public void checkBudgets(User user, Transaction transaction) {

        if (transaction.getType() != TransactionType.EXPENSE) {
            return;
        }

        if (transaction.getCategory() == null) {
            return;
        }

        List<Budget> budgets = budgetRepository.findAllByUserId(user.getId());

        for (Budget budget : budgets) {

            boolean categoryMatch = budget.getCategories().stream()
                    .anyMatch(c -> c.getId().equals(transaction.getCategory().getId()));


            if (!categoryMatch) continue;

            if (transaction.getTransactionDate().isBefore(budget.getStartDate()) ||
                    transaction.getTransactionDate().isAfter(budget.getEndDate())) {

                continue;
            }

            if (budget.getLimitAmount().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }

            BigDecimal spent = calculateSpent(budget);

            int percent = spent
                    .divide(budget.getLimitAmount(), 2, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .intValue();


            Integer threshold = budget.getThresholdPercent();

            if (threshold == null) {
                continue;
            }

            boolean emailEnabled = Boolean.TRUE.equals(budget.getEmailNotificationsEnabled());

            if (percent >= threshold && emailEnabled) {


                try {
                    mailService.sendBudgetWarning(
                            user.getEmail(),
                            budget.getName(),
                            percent
                    );

                } catch (Exception e) {
                    log.error("❌ Email failed: {}", e.getMessage(), e);
                    auditLogService.log(
                            "ERROR",
                            "Budget",
                            "ERROR",
                            "Budget warning email failed: budgetId=" + budget.getId(),
                            user.getEmail(),
                            e
                    );
                }
            }
        }
    }

    private Budget getBudget(Long id, User user) {
        return budgetRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));
    }

    private BigDecimal calculateSpent(Budget budget) {
        return budgetRepository.calculateSpentAmount(
                budget.getUser().getId(),
                budget.getCategories(),
                budget.getStartDate(),
                budget.getEndDate()
        );
    }

    private BudgetDto mapToDto(Budget budget, BigDecimal spent) {

        int percent = 0;

        if (budget.getLimitAmount().compareTo(BigDecimal.ZERO) > 0) {
            percent = spent
                    .divide(budget.getLimitAmount(), 2, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100))
                    .intValue();
        }

        return BudgetDto.builder()
                .id(budget.getId())
                .name(budget.getName())
                .limitAmount(budget.getLimitAmount())
                .currencyCode(budget.getCurrencyCode())
                .startDate(budget.getStartDate())
                .endDate(budget.getEndDate())
                .spent(spent)
                .percentUsed(percent)
                .build();
    }
}
