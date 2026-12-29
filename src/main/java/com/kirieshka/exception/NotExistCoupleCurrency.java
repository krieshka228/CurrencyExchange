package com.kirieshka.exception;

public class NotExistCoupleCurrency extends RuntimeException {
    public NotExistCoupleCurrency(String message, Throwable ex) {
        super(message, ex);
    }
}
