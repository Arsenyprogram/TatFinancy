package com.example.TatFinance.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class OAuthLoginException extends RuntimeException {

    private final HttpStatus status;

    public OAuthLoginException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public OAuthLoginException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
}
