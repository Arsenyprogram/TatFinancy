package com.example.TatFinance.service;

import com.example.TatFinance.entity.AuditLog;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.enums.Role;
import com.example.TatFinance.exception.ResourceNotFoundException;
import com.example.TatFinance.repository.AccountRepository;
import com.example.TatFinance.repository.AuditLogRepository;
import com.example.TatFinance.repository.BudgetRepository;
import com.example.TatFinance.repository.CategoryRepository;
import com.example.TatFinance.repository.TransactionRepository;
import com.example.TatFinance.repository.UserRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final AccountRepository accountRepository;
    private final CategoryRepository categoryRepository;
    private final AuditLogRepository auditLogRepository;
    private final AuditLogService auditLogService;

    @Override
    public long getUsersCount() {
        return userRepository.count();
    }

    @Override
    public long getTransactionsCount() {
        return transactionRepository.count();
    }

    @Override
    public long getLogsCount() {
        return auditLogRepository.count();
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll(Sort.by(Sort.Direction.ASC, "id"));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = getUser(id);
        try {
            transactionRepository.deleteByUserId(id);
        } catch (RuntimeException exception) {
            auditLogService.log(
                    "ERROR",
                    "Transaction",
                    null,
                    "DELETE",
                    exception.getMessage(),
                    null,
                    "adminDeleteUserId=" + id,
                    exception
            );
            throw exception;
        }
        budgetRepository.deleteByUserId(id);
        accountRepository.deleteByUserId(id);
        categoryRepository.deleteByUserId(id);
        userRepository.delete(user);
        auditLogService.log("INFO", "User", "DELETE", "Admin deleted user: id=" + id, null, null);
    }

    @Override
    @Transactional
    public void changeRole(Long id, Role role) {
        User user = getUser(id);
        user.setRole(role);
        userRepository.save(user);
        auditLogService.log("INFO", "User", "UPDATE", "Admin changed user role: id=" + id, null, null);
    }

    @Override
    @Transactional
    public void toggleUserEnabled(Long id) {
        User user = getUser(id);
        user.setEnabled(Boolean.FALSE.equals(user.getEnabled()));
        userRepository.save(user);
        auditLogService.log("INFO", "User", "UPDATE", "Admin toggled user enabled: id=" + id, null, null);
    }

    @Override
    public List<AuditLog> getLogsFiltered(String level, String entityName, String username) {
        return auditLogRepository.findAll(logSpecification(level, entityName, username),
                Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Specification<AuditLog> logSpecification(String level, String entityName, String username) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (level != null && !level.isBlank()) {
                predicates.add(cb.equal(root.get("level"), level));
            }
            if (entityName != null && !entityName.isBlank()) {
                predicates.add(cb.equal(root.get("entityName"), entityName));
            }
            if (username != null && !username.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("username")), "%" + username.toLowerCase() + "%"));
            }

            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}
