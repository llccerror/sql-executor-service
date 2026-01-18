package com.sql.executor.exception;

public class SqlSecurityException extends RuntimeException {

    private String securityIssue;

    public SqlSecurityException(String message) {
        super(message);
    }

    public SqlSecurityException(String message, String securityIssue) {
        super(message);
        this.securityIssue = securityIssue;
    }

    public SqlSecurityException(String message, Throwable cause) {
        super(message, cause);
    }

    public String getSecurityIssue() {
        return securityIssue;
    }
}