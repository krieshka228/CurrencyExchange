package com.kirieshka.exception;

public class DatabaseAddException extends RuntimeException{
 private static final long serialVersionUID = 1L;
 private int errorCode;
 private String sqlState;
public DatabaseAddException(String message, Throwable cause, int errorCode, String sqlState)
{
 super(message, cause);
 this.errorCode = errorCode;
 this.sqlState = sqlState;
}

 public String getSqlState() {
  return sqlState;
 }

 public int getErrorCode() {
  return errorCode;
 }
}
