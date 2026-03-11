package com.onclass.capability.domain.exception;

import lombok.Getter;

@Getter
public abstract class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    protected BusinessException(ErrorCode errorCode, String message) { // Constructor usado por las subclases.
        super(message);
        this.errorCode = errorCode;
    }
}
