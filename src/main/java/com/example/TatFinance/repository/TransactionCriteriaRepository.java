package com.example.TatFinance.repository;

import com.example.TatFinance.entity.Category;
import com.example.TatFinance.entity.Transaction;
import com.example.TatFinance.enums.TransactionType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class TransactionCriteriaRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public List<Transaction> searchTransactions(
            Long userId,
            Long accountId,
            Long categoryId,
            TransactionType type,
            LocalDate dateFrom,
            LocalDate dateTo
    ) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Transaction> query = cb.createQuery(Transaction.class);
        Root<Transaction> transaction = query.from(Transaction.class);

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(transaction.get("user").get("id"), userId));

        if (accountId != null) {
            predicates.add(cb.equal(transaction.get("account").get("id"), accountId));
        }
        if (categoryId != null) {
            predicates.add(cb.equal(transaction.get("category").get("id"), categoryId));
        }
        if (type != null) {
            predicates.add(cb.equal(transaction.get("type"), type));
        }
        if (dateFrom != null) {
            predicates.add(cb.greaterThanOrEqualTo(transaction.get("transactionDate"), dateFrom));
        }
        if (dateTo != null) {
            predicates.add(cb.lessThanOrEqualTo(transaction.get("transactionDate"), dateTo));
        }

        query.where(predicates.toArray(Predicate[]::new));
        query.orderBy(
                cb.desc(transaction.get("transactionDate")),
                cb.desc(transaction.get("createdAt"))
        );

        return entityManager.createQuery(query).getResultList();
    }

    public List<Transaction> findFiltered(
            Long userId,
            Long categoryId,
            TransactionType type,
            LocalDate dateFrom,
            LocalDate dateTo
    ) {
        return searchTransactions(userId, null, categoryId, type, dateFrom, dateTo);
    }

    public List<Object[]> getExpenseChartData(Long userId, LocalDate dateFrom, LocalDate dateTo) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Tuple> query = cb.createTupleQuery();
        Root<Transaction> transaction = query.from(Transaction.class);
        Join<Transaction, Category> category = transaction.join("category");

        List<Predicate> predicates = new ArrayList<>();
        predicates.add(cb.equal(transaction.get("user").get("id"), userId));
        predicates.add(cb.equal(transaction.get("type"), TransactionType.EXPENSE));

        if (dateFrom != null) {
            predicates.add(cb.greaterThanOrEqualTo(transaction.get("transactionDate"), dateFrom));
        }
        if (dateTo != null) {
            predicates.add(cb.lessThanOrEqualTo(transaction.get("transactionDate"), dateTo));
        }

        Expression<BigDecimal> total = cb.coalesce(
                cb.sum(transaction.get("amountInBaseCurrency")),
                BigDecimal.ZERO
        );

        query.multiselect(category.get("name"), total);
        query.where(predicates.toArray(Predicate[]::new));
        query.groupBy(category.get("name"));
        query.orderBy(cb.desc(total));

        return entityManager.createQuery(query)
                .getResultList()
                .stream()
                .map(row -> new Object[]{row.get(0), row.get(1)})
                .toList();
    }
}
