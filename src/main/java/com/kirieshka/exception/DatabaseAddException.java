package com.kirieshka.exception;

public class DatabaseAddException extends RuntimeException{
 private static final long serialVersionUID = 1L;
public DatabaseAddException(String message, Throwable cause)
{
 super(message, cause);
}
}
