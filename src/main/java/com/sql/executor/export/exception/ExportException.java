package com.sql.executor.export.exception;

public class ExportException extends RuntimeException {

    private String errorCode;

    public ExportException(String message) {
        super(message);
    }

    public ExportException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public ExportException(String message, Throwable cause) {
        super(message, cause);
    }

    public String getErrorCode() {
        return errorCode;
    }

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }
}
