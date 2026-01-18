package com.sql.executor.exception;

import com.sql.executor.dto.SqlExecutionResponse;
import com.sql.executor.util.EnvironmentUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(SQLException.class)
    public ResponseEntity<SqlExecutionResponse> handleSQLException(SQLException e) {
        logger.error("SQL exception: {}", e.getMessage(), e);

        String userMessage;
        if (EnvironmentUtil.isDevelopmentEnvironment()) {
            userMessage = "Database error: " + e.getMessage();
        } else {
            userMessage = "Database error occurred. Please check your SQL syntax.";
        }

        SqlExecutionResponse response = SqlExecutionResponse.failure(userMessage);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(SqlSecurityException.class)
    public ResponseEntity<SqlExecutionResponse> handleSqlSecurityException(SqlSecurityException e) {
        logger.error("Security exception: {}", e.getMessage(), e);
        SqlExecutionResponse response = SqlExecutionResponse.failure(
            "Security violation: " + e.getMessage()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    @ExceptionHandler(SqlExecutionException.class)
    public ResponseEntity<SqlExecutionResponse> handleSqlExecutionException(SqlExecutionException e) {
        logger.error("SQL execution exception: {}", e.getMessage(), e);

        String userMessage;
        if (EnvironmentUtil.isDevelopmentEnvironment()) {
            userMessage = "Execution error: " + e.getMessage();
        } else {
            userMessage = "SQL execution failed. Please check your query.";
        }

        SqlExecutionResponse response = SqlExecutionResponse.failure(userMessage);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(MethodArgumentNotValidException e) {
        logger.error("Validation exception: {}", e.getMessage(), e);
        
        Map<String, Object> errors = new HashMap<>();
        Map<String, String> fieldErrors = new HashMap<>();
        
        for (FieldError error : e.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        
        errors.put("success", false);
        errors.put("message", "Validation failed");
        errors.put("errors", fieldErrors);
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<SqlExecutionResponse> handleIllegalArgumentException(IllegalArgumentException e) {
        logger.error("Illegal argument exception: {}", e.getMessage(), e);
        SqlExecutionResponse response = SqlExecutionResponse.failure(
            "Invalid argument: " + e.getMessage()
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<SqlExecutionResponse> handleGenericException(Exception e) {
        logger.error("Unexpected exception: {}", e.getMessage(), e);

        String userMessage;
        if (EnvironmentUtil.isDevelopmentEnvironment()) {
            userMessage = "An unexpected error occurred: " + e.getMessage();
        } else {
            userMessage = "An unexpected error occurred. Please try again later.";
        }

        SqlExecutionResponse response = SqlExecutionResponse.failure(userMessage);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
