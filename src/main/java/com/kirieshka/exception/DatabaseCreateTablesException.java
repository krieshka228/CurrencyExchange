package com.kirieshka.exception;

public class DatabaseCreateTablesException extends RuntimeException {
    public DatabaseCreateTablesException(String message, Throwable ex) {
        super(message, ex);
    }
}
