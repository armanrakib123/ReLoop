package com.reloop.common;

import org.springframework.http.HttpStatus;

public class TenantAccessDeniedException extends BusinessException {
    public TenantAccessDeniedException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
