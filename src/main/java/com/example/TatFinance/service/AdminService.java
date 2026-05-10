package com.example.TatFinance.service;

import com.example.TatFinance.entity.AuditLog;
import com.example.TatFinance.entity.User;
import com.example.TatFinance.enums.Role;

import java.util.List;

public interface AdminService {

    long getUsersCount();

    long getTransactionsCount();

    long getLogsCount();

    List<User> getAllUsers();

    void deleteUser(Long id);

    void changeRole(Long id, Role role);

    void toggleUserEnabled(Long id);

    List<AuditLog> getLogsFiltered(String level, String entityName, String username);
}
