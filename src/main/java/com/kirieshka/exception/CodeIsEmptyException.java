package com.kirieshka.exception;

public class CodeIsEmptyException extends BaseException{
    public CodeIsEmptyException(String message , int errorCode) {
        super(message, errorCode);
    }

}
