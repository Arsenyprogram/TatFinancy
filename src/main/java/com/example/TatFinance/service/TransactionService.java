package com.example.TatFinance.service;

import com.example.TatFinance.dto.TransactionDto;
import com.example.TatFinance.entity.Transaction;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.enums.TransactionType;
import com.example.TatFinance.form.TransactionRequest;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface TransactionService {

    void create(TransactionRequest request, User user, MultipartFile file);

    void update(Long id, TransactionRequest request, User user);

    void delete(Long id, User user);

    List<TransactionDto> getUserTransactions(User user);

    TransactionDto getByIdAndUser(Long id, User user);

    List<TransactionDto> getLast10ByAccountId(Long accountId, User user);

    List<TransactionDto> getLast30DaysByCategory(Long categoryId, Long userId);

    List<TransactionDto> getFilteredTransactions(
            User user,
            Long categoryId,
            TransactionType type,
            LocalDate dateFrom,
            LocalDate dateTo
    );

    Map<String, BigDecimal> getExpenseChartData(User user, LocalDate dateFrom, LocalDate dateTo);
}
