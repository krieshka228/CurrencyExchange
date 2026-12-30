package com.kirieshka.exception;

public class NotExistCurrencyException extends RuntimeException{
    public NotExistCurrencyException (String message, Throwable ex)
    {
        super(message,ex);
    }
}
