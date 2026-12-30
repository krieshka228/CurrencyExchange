package com.kirieshka.exception;

public class DatabaseAddException extends RuntimeException{
 private static final long serialVersionUID = 1L;
 private int errorCode;
public DatabaseAddException(String message, Throwable cause, int errorCode)
{
 super(message, cause);
 this.errorCode = errorCode;
}

 public int getErrorCode() {
  return errorCode;
 }
}
