package com.kirieshka.exception;

public abstract class BaseException extends RuntimeException {
    private int errorCode;
    public BaseException(String message, int errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public int getErrorCode() {
        return errorCode;
    }
}
