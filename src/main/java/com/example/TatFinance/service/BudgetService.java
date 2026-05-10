package com.example.TatFinance.service;

import com.example.TatFinance.dto.BudgetDto;
import com.example.TatFinance.entity.Transaction;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.form.BudgetRequest;

import java.util.List;

public interface BudgetService {

    BudgetDto create(BudgetRequest request, User user);

    BudgetDto update(Long id, BudgetRequest request, User user);

    void delete(Long id, User user);

    BudgetDto getById(Long id, User user);

    List<BudgetDto> getUserBudgets(User user);

    void checkBudgets(User user, Transaction transaction);
}