package com.sql.executor.aspect;

import com.sql.executor.dto.SqlExecutionRequest;
import com.sql.executor.dto.SqlExecutionResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class SqlExecutionAuditAspect {

    private static final Logger auditLogger = LoggerFactory.getLogger("SQL_AUDIT");

    @Around("execution(* com.sql.executor.controller.SqlExecutionController.executeSql(..))")
    public Object auditSqlExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        SqlExecutionRequest request = (SqlExecutionRequest) args[0];
        
        String sqlScript = request.getSqlScript();
        String maskedSql = maskSensitiveData(sqlScript);
        
        auditLogger.info("SQL Execution Started - Script: {}", maskedSql);
        long startTime = System.currentTimeMillis();
        
        try {
            Object result = joinPoint.proceed();
            SqlExecutionResponse response = (SqlExecutionResponse) result;
            long executionTime = System.currentTimeMillis() - startTime;
            
            auditLogger.info(
                "SQL Execution Completed - Success: {}, Time: {}ms, AffectedRows: {}, ResultRows: {}",
                response.isSuccess(),
                executionTime,
                response.getAffectedRows(),
                response.getQueryResult() != null ? response.getQueryResult().getRowCount() : 0
            );
            
            return result;
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            auditLogger.error(
                "SQL Execution Failed - Time: {}ms, Error: {}",
                executionTime,
                e.getMessage()
            );
            throw e;
        }
    }

    private String maskSensitiveData(String sql) {
        String masked = sql;
        
        masked = masked.replaceAll("'[^']*'", "'***'");
        masked = masked.replaceAll("\"[^\"]*\"", "\"***\"");
        
        if (masked.length() > 500) {
            masked = masked.substring(0, 500) + "...";
        }
        
        return masked;
    }
}