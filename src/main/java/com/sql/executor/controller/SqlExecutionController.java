package com.sql.executor.controller;

import com.sql.executor.dto.SqlExecutionRequest;
import com.sql.executor.dto.SqlExecutionResponse;
import com.sql.executor.exception.SqlExecutionException;
import com.sql.executor.exception.SqlSecurityException;
import com.sql.executor.service.SqlExecutionService;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import javax.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sql")
public class SqlExecutionController {

    private static final Logger logger = LoggerFactory.getLogger(SqlExecutionController.class);

    @Autowired
    private SqlExecutionService sqlExecutionService;

    @PostMapping("/execute")
    @RateLimiter(name = "sqlExecution", fallbackMethod = "rateLimitFallback")
    @CircuitBreaker(name = "sqlExecution", fallbackMethod = "circuitBreakerFallback")
    public ResponseEntity<SqlExecutionResponse> executeSql(@Valid @RequestBody SqlExecutionRequest request) {
        logger.info("Received SQL execution request");
        
        try {
            SqlExecutionResponse response = sqlExecutionService.executeSqlScript(request.getSqlScript());
            logger.info("SQL execution completed successfully");
            return ResponseEntity.ok(response);
        } catch (SqlSecurityException e) {
            logger.error("Security violation: {}", e.getMessage(), e);
            SqlExecutionResponse errorResponse = SqlExecutionResponse.failure(
                "Security violation: " + e.getMessage()
            );
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(errorResponse);
        } catch (SqlExecutionException e) {
            logger.error("SQL execution error: {}", e.getMessage(), e);
            SqlExecutionResponse errorResponse = SqlExecutionResponse.failure(
                "Execution error: " + e.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        } catch (Exception e) {
            logger.error("Unexpected error: {}", e.getMessage(), e);
            SqlExecutionResponse errorResponse = SqlExecutionResponse.failure(
                "Unexpected error: " + e.getMessage()
            );
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
        }
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        try {
            sqlExecutionService.testConnection();
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            logger.error("Health check failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Database connection failed");
        }
    }

    public ResponseEntity<SqlExecutionResponse> rateLimitFallback(SqlExecutionRequest request, Exception e) {
        logger.warn("Rate limit exceeded for SQL execution request");
        SqlExecutionResponse errorResponse = SqlExecutionResponse.failure(
            "Too many requests. Please try again later."
        );
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(errorResponse);
    }

    public ResponseEntity<SqlExecutionResponse> circuitBreakerFallback(SqlExecutionRequest request, Exception e) {
        logger.error("Circuit breaker activated for SQL execution");
        SqlExecutionResponse errorResponse = SqlExecutionResponse.failure(
            "Service is temporarily unavailable. Please try again later."
        );
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(errorResponse);
    }
}
