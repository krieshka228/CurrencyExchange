package com.kirieshka.exception;

public class DatabaseFindExeption extends RuntimeException {
    public DatabaseFindExeption(String message, Throwable cause) {
        super(message, cause);
    }
}
