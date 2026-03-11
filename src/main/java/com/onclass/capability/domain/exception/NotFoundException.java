package com.onclass.capability.domain.exception;

public class NotFoundException extends BusinessException {

    public NotFoundException(String message) {
        this(ErrorCode.NOT_FOUND_ERROR, message);
    }

    public NotFoundException(ErrorCode errorCode, String message) { // Permite instanciar la excepcion con mas control.
        super(errorCode, message); // Inicializa la excepcion base.
    }
}
