package com.kirieshka.exception;

public class DatabaseFindException extends BaseException {
    public DatabaseFindException(String message, int errorCode) {
        super(message, errorCode);
    }
}
