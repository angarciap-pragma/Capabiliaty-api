package com.onclass.capability.domain.exception;

public class ValidationException extends BusinessException {

    public ValidationException(String message) {
        this(ErrorCode.VALIDATION_ERROR, message);
    }

    public ValidationException(ErrorCode errorCode, String message) { // Permite crear validaciones con otro codigo.
        super(errorCode, message);
    }
}
