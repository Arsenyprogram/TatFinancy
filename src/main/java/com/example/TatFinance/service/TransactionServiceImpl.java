package com.example.TatFinance.service;

import com.example.TatFinance.dto.TransactionDto;
import com.example.TatFinance.entity.Account;
import com.example.TatFinance.entity.Category;
import com.example.TatFinance.entity.Transaction;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.enums.TransactionType;
import com.example.TatFinance.exception.InvalidCurrencyException;
import com.example.TatFinance.exception.ResourceNotFoundException;
import com.example.TatFinance.form.TransactionRequest;
import com.example.TatFinance.mapper.TransactionMapper;
import com.example.TatFinance.repository.AccountRepository;
import com.example.TatFinance.repository.TransactionCriteriaRepository;
import com.example.TatFinance.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryService categoryService;
    private final ExchangeRateService exchangeRateService;
    private final FileStorageService fileStorageService;
    private final BudgetService budgetService;
    private final AccountService accountService;
    private final TransactionMapper transactionMapper;
    private final AccountRepository accountRepository;
    private final AuditLogService auditLogService;
    private final TransactionCriteriaRepository transactionCriteriaRepository;


    @Override
    @Transactional
    public void create(TransactionRequest request, User user, MultipartFile file) {
        Long transactionId = null;
        try {
            if (request.getCurrencyCode() == null || request.getCurrencyCode().isBlank()) {
                throw new InvalidCurrencyException("Выберите валюту");
            }

            BigDecimal rate = exchangeRateService.getRate(
                    request.getCurrencyCode(),
                    user.getBaseCurrencyCode()
            );

            log.info("transaction - " + rate.toString());

            BigDecimal amountInBase = request.getAmount().multiply(rate);

            log.info("transaction - " + request.getAmount().toString());

            log.info("transaction - " + amountInBase.toString());


            Category category = null;

            if (request.getCategoryId() != null) {
                category = categoryService.getEntityById(request.getCategoryId(), user);
            }

            String fileName = null;
            String filePath = null;

            if (file != null && !file.isEmpty()) {
                fileName = file.getOriginalFilename();
                filePath = fileStorageService.save(file);
            }

            Account account = accountService.getEntityById(request.getAccountId(), user);

            Transaction transaction = Transaction.builder()
                    .title(request.getTitle())
                    .description(request.getDescription())
                    .type(request.getType())
                    .amountOriginal(request.getAmount())
                    .currencyCodeOriginal(request.getCurrencyCode())
                    .exchangeRateToBase(rate)
                    .amountInBaseCurrency(amountInBase)
                    .transactionDate(request.getTransactionDate())
                    .createdAt(LocalDateTime.now())
                    .user(user)
                    .account(account)
                    .category(category)
                    .receiptFileName(fileName)
                    .receiptPath(filePath)
                    .build();

            Transaction savedTransaction = transactionRepository.save(transaction);
            transactionId = savedTransaction.getId();


            accountService.updateAccountBalance(account, transaction);
            accountRepository.save(account);

            budgetService.checkBudgets(user, transaction);

            auditLogService.log(
                    "INFO",
                    "Transaction",
                    "CREATE",
                    "Transaction created: id=" + savedTransaction.getId(),
                    user.getEmail(),
                    null
            );
        } catch (RuntimeException exception) {
            logTransactionError("CREATE", transactionId, user, exception,
                    transactionRequestContext(request) + ", hasFile=" + (file != null && !file.isEmpty()));
            throw exception;
        }

    }




    @Override
    @Transactional
    public void update(Long id, TransactionRequest request, User user) {
        try {

            Transaction transaction = transactionRepository.findByIdAndUser(id, user)
                    .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

            BigDecimal rate = exchangeRateService.getRate(
                    request.getCurrencyCode(),
                    transaction.getUser().getBaseCurrencyCode()
            );

            BigDecimal newAmountBase = request.getAmount().multiply(rate);

            Account account = transaction.getAccount();

            if (transaction.getType() == TransactionType.EXPENSE) {
                account.setBalance(account.getBalance().add(transaction.getAmountInBaseCurrency()));
            } else {
                account.setBalance(account.getBalance().subtract(transaction.getAmountInBaseCurrency()));
            }

            transaction.setAmountOriginal(request.getAmount());
            transaction.setExchangeRateToBase(rate);
            transaction.setAmountInBaseCurrency(newAmountBase);

            if (request.getCategoryId() != null) {
                Category category = categoryService.getEntityById(request.getCategoryId(), user);
                transaction.setCategory(category);
            }

            if (transaction.getType() == TransactionType.EXPENSE) {
                account.setBalance(account.getBalance().subtract(newAmountBase));
            } else {
                account.setBalance(account.getBalance().add(newAmountBase));
            }

            accountRepository.save(account);
            Transaction savedTransaction = transactionRepository.save(transaction);

            budgetService.checkBudgets(transaction.getUser(), transaction);
            auditLogService.log(
                    "INFO",
                    "Transaction",
                    "UPDATE",
                    "Transaction updated: id=" + savedTransaction.getId(),
                    user.getEmail(),
                    null
            );
        } catch (RuntimeException exception) {
            logTransactionError("UPDATE", id, user, exception, transactionRequestContext(request));
            throw exception;
        }
    }

    @Override
    public TransactionDto getByIdAndUser(Long id, User user) {
        try {

            Transaction transaction = transactionRepository.findByIdAndUser(id, user)
                    .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

            return transactionMapper.toDto(transaction);
        } catch (RuntimeException exception) {
            logTransactionError("READ", id, user, exception, "transactionId=" + id);
            throw exception;
        }
    }

    @Override
    @Transactional
    public void delete(Long id, User user) {
        try {
            Transaction transaction = transactionRepository.findByIdAndUser(id, user)
                    .orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

            transactionRepository.delete(transaction);
            auditLogService.log(
                    "INFO",
                    "Transaction",
                    "DELETE",
                    "Transaction deleted: id=" + transaction.getId(),
                    user.getEmail(),
                    null
            );
        } catch (RuntimeException exception) {
            logTransactionError("DELETE", id, user, exception, "transactionId=" + id);
            throw exception;
        }
    }


    @Override
    public List<TransactionDto> getUserTransactions(User user) {
        try {
            return transactionRepository.findAllByUserId(user.getId())
                    .stream()
                    .map(transactionMapper::toDto)
                    .toList();
        } catch (RuntimeException exception) {
            logTransactionError("READ", null, user, exception, "userId=" + user.getId());
            throw exception;
        }
    }



    @Override
    public List<TransactionDto> getLast10ByAccountId(Long accountId, User user) {
        try {
            return transactionRepository
                    .findTop10ByAccountIdAndUserIdOrderByTransactionDateDesc(accountId, user.getId())
                    .stream()
                    .map(transactionMapper::toDto)
                    .toList();
        } catch (RuntimeException exception) {
            logTransactionError("READ", null, user, exception, "accountId=" + accountId + ", userId=" + user.getId());
            throw exception;
        }
    }

    @Override
    public List<TransactionDto> getLast30DaysByCategory(Long categoryId, Long userId) {
        try {
            return transactionRepository
                    .findByCategoryIdAndUserIdAndTransactionDateAfter(
                            categoryId,
                            userId,
                            LocalDate.now().minusDays(30)
                    )
                    .stream()
                    .map(transactionMapper::toDto)
                    .toList();
        } catch (RuntimeException exception) {
            logTransactionError("READ", null, null, exception, "categoryId=" + categoryId + ", userId=" + userId);
            throw exception;
        }
    }

    @Override
    public List<TransactionDto> getFilteredTransactions(
            User user,
            Long categoryId,
            TransactionType type,
            LocalDate dateFrom,
            LocalDate dateTo
    ) {
        try {
            return transactionCriteriaRepository.findFiltered(
                            user.getId(),
                            categoryId,
                            type,
                            dateFrom,
                            dateTo
                    ).stream()
                    .map(transactionMapper::toDto)
                    .toList();
        } catch (RuntimeException exception) {
            logTransactionError("SEARCH", null, user, exception,
                    "categoryId=" + categoryId + ", type=" + type + ", dateFrom=" + dateFrom + ", dateTo=" + dateTo);
            throw exception;
        }
    }

    @Override
    public Map<String, BigDecimal> getExpenseChartData(User user, LocalDate dateFrom, LocalDate dateTo) {
        try {
            List<Object[]> rows = transactionCriteriaRepository.getExpenseChartData(user.getId(), dateFrom, dateTo);

            Map<String, BigDecimal> result = new LinkedHashMap<>();
            for (Object[] row : rows) {
                String label = (String) row[0];
                BigDecimal value = (BigDecimal) row[1];
                result.put(label, value);
            }

            return result;
        } catch (RuntimeException exception) {
            logTransactionError("STATISTICS", null, user, exception,
                    "dateFrom=" + dateFrom + ", dateTo=" + dateTo);
            throw exception;
        }
    }

    private void logTransactionError(String operation, Long entityId, User user, RuntimeException exception, String context) {
        auditLogService.log(
                "ERROR",
                "Transaction",
                entityId,
                operation,
                exception.getMessage(),
                user == null ? null : user.getEmail(),
                context,
                exception
        );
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
