package com.kirieshka.exception;

public class NotExistCurrencyException extends BaseException{
    public NotExistCurrencyException (String message, int errorCode)
    {
        super(message, errorCode);
    }
}
