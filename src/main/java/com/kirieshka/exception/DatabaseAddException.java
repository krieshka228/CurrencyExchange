package com.kirieshka.exception;

public class DatabaseAddException extends BaseException{
 private static final long serialVersionUID = 1L;
 private String sqlState;
public DatabaseAddException(String message, int errorCode)
{
 super(message, errorCode);
}
}

