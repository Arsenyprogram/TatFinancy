package com.example.TatFinance.repository;

import com.example.TatFinance.entity.Budget;
import com.example.TatFinance.entity.Category;
import com.example.TatFinance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findAllByUserId(Long userId);

    Optional<Budget> findByIdAndUser(Long id, User user);

    void deleteByUserId(Long userId);

    @Query("""
        select coalesce(sum(t.amountInBaseCurrency), 0)
        from Transaction t
        where t.user.id = :userId
          and t.type = 'EXPENSE'
          and t.category in :categories
          and t.transactionDate between :startDate and :endDate
    """)
    java.math.BigDecimal calculateSpentAmount(
            Long userId,
            Set<Category> categories,
            LocalDate startDate,
            LocalDate endDate
    );
}
