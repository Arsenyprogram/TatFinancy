package com.example.TatFinance.service;

import com.example.TatFinance.entity.AuditLog;
import com.example.TatFinance.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogServiceImpl implements AuditLogService {

    private static final int MAX_MESSAGE_LENGTH = 1000;
    private static final int MAX_STACKTRACE_LENGTH = 1000;

    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String level, String entity, String operation, String message, String username, Exception ex) {
        log(level, entity, null, operation, message, username, null, ex);
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void log(String level, String entity, Long entityId, String operation, String message, String username, String context, Exception ex) {
        try {
            AuditLog auditLog = AuditLog.builder()
                    .level(level)
                    .entityName(entity)
                    .entityId(entityId)
                    .operationType(operation)
                    .message(truncate(message, MAX_MESSAGE_LENGTH))
                    .context(truncate(context, MAX_STACKTRACE_LENGTH))
                    .username(resolveUsername(username))
                    .createdAt(LocalDateTime.now())
                    .stackTraceShort(shortStackTrace(ex))
                    .build();

            auditLogRepository.save(auditLog);
        } catch (Exception auditException) {
            log.error("Failed to write audit log", auditException);
        }
    }

    private String resolveUsername(String username) {
        if (username != null && !username.isBlank()) {
            return username;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return "anonymous";
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof UserDetails userDetails) {
            return userDetails.getUsername();
        }
        if (principal instanceof String value && !value.isBlank() && !"anonymousUser".equals(value)) {
            return value;
        }

        return "anonymous";
    }

    private String shortStackTrace(Exception ex) {
        if (ex == null) {
            return null;
        }

        StringWriter stringWriter = new StringWriter();
        ex.printStackTrace(new PrintWriter(stringWriter));
        return truncate(stringWriter.toString(), MAX_STACKTRACE_LENGTH);
    }

    private String truncate(String value, int maxLength) {
        if (value == null || value.length() <= maxLength) {
            return value;
        }

        return value.substring(0, maxLength);
    }
}
