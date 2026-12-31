package com.kirieshka.exception;

public class DataBaseEditException extends RuntimeException {
    private int errorCode;
    public DataBaseEditException(String message, int errorCode) {
        super(message);
        this.errorCode = errorCode;
    }
}
