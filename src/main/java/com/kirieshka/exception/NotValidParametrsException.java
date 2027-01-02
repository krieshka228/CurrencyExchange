package com.kirieshka.exception;

public class NotValidParametrsException extends BaseException {
    public NotValidParametrsException(String message, int errorCode) {
        super(message, errorCode);
    }
}
