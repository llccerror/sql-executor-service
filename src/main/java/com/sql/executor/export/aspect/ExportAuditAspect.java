package com.sql.executor.export.aspect;

import com.sql.executor.export.dto.ExportRequest;
import com.sql.executor.export.dto.ExportResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.http.ResponseEntity;

@Aspect
@Component
public class ExportAuditAspect {

    private static final Logger auditLogger = LoggerFactory.getLogger("EXPORT_AUDIT");

    @Around("execution(* com.sql.executor.export.controller.SqlExportController.createExportTask(..))")
    public Object auditExportCreation(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        ExportRequest request = (ExportRequest) args[0];
        String authorizationHeader = (String) args[1];

        String createdBy = extractUsernameFromHeader(authorizationHeader);
        String maskedSql = maskSensitiveData(request.getSqlScript());

        auditLogger.info("Export Task Created - CreatedBy: {}, SQL: {}", createdBy, maskedSql);
        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;

            if (result instanceof ResponseEntity) {
                ResponseEntity<?> responseEntity = (ResponseEntity<?>) result;
                Object body = responseEntity.getBody();

                if (body instanceof ExportResponse) {
                    ExportResponse response = (ExportResponse) body;
                    auditLogger.info(
                            "Export Task Creation Result - Success: {}, TaskId: {}, Time: {}ms",
                            response.isSuccess(),
                            response.getTaskId(),
                            executionTime
                    );
                }
            }

            return result;

        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            auditLogger.error(
                    "Export Task Creation Failed - CreatedBy: {}, Time: {}ms, Error: {}",
                    createdBy,
                    executionTime,
                    e.getMessage()
            );
            throw e;
        }
    }

    private String maskSensitiveData(String sql) {
        if (sql == null) {
            return null;
        }

        String masked = sql;

        masked = masked.replaceAll("'[^']*'", "'***'");
        masked = masked.replaceAll("\"[^\"]*\"", "\"***\"");

        if (masked.length() > 500) {
            masked = masked.substring(0, 500) + "...";
        }

        return masked;
    }

    private String extractUsernameFromHeader(String header) {
        if (header != null && header.startsWith("Bearer ")) {
            return "authenticated_user";
        }
        return "anonymous";
    }
}
