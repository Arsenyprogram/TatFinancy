package com.example.TatFinance.exception;

import com.example.TatFinance.dto.ErrorResponse;
import com.example.TatFinance.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@ControllerAdvice
@Slf4j
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final AuditLogService auditLogService;

    @ExceptionHandler(ResourceNotFoundException.class)
    public Object resourceNotFound(ResourceNotFoundException exception, HttpServletRequest request) {
        log.warn("Resource not found: path={}, message={}", request.getRequestURI(), exception.getMessage());
        auditLogService.log(logLevel(request), entityFromPath(request), entityIdFromPath(request), "ERROR",
                exception.getMessage(), null, requestContext(request), exception);
        return buildResponse(HttpStatus.NOT_FOUND, exception.getMessage(), request);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Object accessDenied(AccessDeniedException exception, HttpServletRequest request) {
        log.warn("Access denied: path={}, message={}", request.getRequestURI(), exception.getMessage());
        auditLogService.log(logLevel(request), entityFromPath(request), entityIdFromPath(request), "ERROR",
                "Access denied", null, requestContext(request), exception);
        return buildResponse(HttpStatus.FORBIDDEN, "Access denied", request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Object methodArgumentNotValid(MethodArgumentNotValidException exception, HttpServletRequest request) {
        String message = validationMessage(exception.getBindingResult().getFieldErrors());
        log.warn("Validation failed: path={}, message={}", request.getRequestURI(), message);
        auditLogService.log(logLevel(request), entityFromPath(request), entityIdFromPath(request), "VALIDATION",
                message, null, requestContext(request), exception);
        return buildResponse(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(BindException.class)
    public Object bindException(BindException exception, HttpServletRequest request) {
        String message = validationMessage(exception.getBindingResult().getFieldErrors());
        log.warn("Binding failed: path={}, message={}", request.getRequestURI(), message);
        auditLogService.log(logLevel(request), entityFromPath(request), entityIdFromPath(request), "VALIDATION",
                message, null, requestContext(request), exception);
        return buildResponse(HttpStatus.BAD_REQUEST, message, request);
    }

    @ExceptionHandler(EmailAlreadyExist.class)
    public Object emailAlreadyExist(EmailAlreadyExist exception, HttpServletRequest request) {
        log.warn("Email already exists: path={}, message={}", request.getRequestURI(), exception.getMessage());
        auditLogService.log("WARN", "User", "ERROR", exception.getMessage(), null, exception);
        return buildResponse(HttpStatus.BAD_REQUEST, exception.getMessage(), request);
    }

    @ExceptionHandler(AccountAlreadyExist.class)
    public Object accountAlreadyExist(AccountAlreadyExist exception, HttpServletRequest request) {
        log.warn("Account already exists: path={}, message={}", request.getRequestURI(), exception.getMessage());
        auditLogService.log("WARN", "Account", "ERROR", exception.getMessage(), null, exception);
        return buildResponse(HttpStatus.BAD_REQUEST, exception.getMessage(), request);
    }

    @ExceptionHandler(OAuthLoginException.class)
    public Object oauthLogin(OAuthLoginException exception, HttpServletRequest request) {
        log.warn("OAuth login failed: path={}, status={}, message={}",
                request.getRequestURI(), exception.getStatus().value(), exception.getMessage());
        auditLogService.log("WARN", "User", "ERROR", exception.getMessage(), null, exception);
        return buildResponse(exception.getStatus(), exception.getMessage(), request);
    }

    @ExceptionHandler(Exception.class)
    public Object exception(Exception exception, HttpServletRequest request) {
        log.error("Unhandled exception: path={}", request.getRequestURI(), exception);
        auditLogService.log("ERROR", entityFromPath(request), entityIdFromPath(request), "ERROR",
                exception.getMessage(), null, requestContext(request), exception);
        return buildResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request);
    }

    private Object buildResponse(HttpStatus status, String message, HttpServletRequest request) {
        ErrorResponse response = ErrorResponse.builder()
                .status(status.value())
                .error(status.getReasonPhrase())
                .message(message)
                .path(request.getRequestURI())
                .timestamp(LocalDateTime.now())
                .build();

        if (isJsonRequest(request)) {
            return ResponseEntity.status(status).body(response);
        }

        ModelAndView modelAndView = new ModelAndView("error/" + status.value());
        modelAndView.setStatus(status);
        modelAndView.addObject("status", response.getStatus());
        modelAndView.addObject("error", response.getError());
        modelAndView.addObject("message", response.getMessage());
        modelAndView.addObject("path", response.getPath());
        modelAndView.addObject("timestamp", response.getTimestamp());
        return modelAndView;
    }

    private boolean isJsonRequest(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        String accept = request.getHeader("Accept");
        String path = request.getRequestURI();

        return "XMLHttpRequest".equalsIgnoreCase(requestedWith)
                || (accept != null && accept.contains("application/json"))
                || path.startsWith("/api");
    }

    private String validationMessage(java.util.List<FieldError> fieldErrors) {
        if (fieldErrors.isEmpty()) {
            return "Validation failed";
        }

        return fieldErrors.stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("; "));
    }

    private String entityFromPath(HttpServletRequest request) {
        String path = request.getRequestURI();

        if (path.startsWith("/accounts")) return "Account";
        if (path.startsWith("/api/categories") || path.startsWith("/categories")) return "Category";
        if (path.startsWith("/transactions")) return "Transaction";
        if (path.startsWith("/budgets")) return "Budget";
        if (path.startsWith("/profile") || path.startsWith("/signUp")
                || path.startsWith("/signIn") || path.startsWith("/auth/github")) return "User";

        return "Application";
    }

    private Long entityIdFromPath(HttpServletRequest request) {
        String[] parts = request.getRequestURI().split("/");
        if (parts.length < 3) {
            return null;
        }

        try {
            return Long.valueOf(parts[2]);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private String requestContext(HttpServletRequest request) {
        return "method=" + request.getMethod() + ", path=" + request.getRequestURI();
    }

    private String logLevel(HttpServletRequest request) {
        return "Transaction".equals(entityFromPath(request)) ? "ERROR" : "WARN";
    }
}
