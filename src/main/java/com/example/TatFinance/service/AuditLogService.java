package com.example.TatFinance.service;

public interface AuditLogService {

    void log(String level, String entity, String operation, String message, String username, Exception ex);

    void log(String level, String entity, Long entityId, String operation, String message, String username, String context, Exception ex);
}
