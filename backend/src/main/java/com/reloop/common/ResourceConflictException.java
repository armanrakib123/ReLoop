package com.reloop.common;

import org.springframework.http.HttpStatus;

public class ResourceConflictException extends BusinessException {
    public ResourceConflictException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
