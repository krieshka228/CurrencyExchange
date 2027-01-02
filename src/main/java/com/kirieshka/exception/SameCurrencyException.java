package com.kirieshka.exception;

public class SameCurrencyException extends BaseException {
    public SameCurrencyException(String message, int errorCode) {
        super(message, errorCode);
    }
}
