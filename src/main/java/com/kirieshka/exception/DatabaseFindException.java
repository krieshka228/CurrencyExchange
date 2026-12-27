package com.kirieshka.exception;

public class DatabaseFindException extends RuntimeException {
    public DatabaseFindException(String message, Throwable cause) {
        super(message, cause);
    }
}
