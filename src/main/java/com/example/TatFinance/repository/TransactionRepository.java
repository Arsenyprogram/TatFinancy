package com.example.TatFinance.repository;

import com.example.TatFinance.entity.Transaction;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.enums.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findAllByUserId(Long userId);

    List<Transaction> findAllByUserIdAndType(Long userId, TransactionType type);

    @Query("""
        select c.name, sum(t.amountInBaseCurrency)
        from Transaction t
        join t.category c
        where t.user.id = :userId
          and t.type = 'EXPENSE'
          and t.transactionDate between :start and :end
        group by c.name
    """)
    List<Object[]> getExpenseStatsByCategory(
            Long userId,
            LocalDate start,
            LocalDate end
    );

    List<Transaction> findTop10ByAccountIdOrderByTransactionDateDesc(Long accountId);

    List<Transaction> findTop10ByAccountIdAndUserIdOrderByTransactionDateDesc(Long accountId, Long userId);

    List<Transaction> findByCategoryIdAndUserIdAndTransactionDateAfter(
            Long categoryId,
            Long userId,
            LocalDate date
    );

    Optional<Transaction> findByIdAndUser(Long id, User user);

    void deleteByUserId(Long userId);

}
