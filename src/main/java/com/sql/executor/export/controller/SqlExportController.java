package com.sql.executor.export.controller;

import com.sql.executor.export.dto.*;
import com.sql.executor.export.entity.ExportTask;
import com.sql.executor.export.executor.ExportTaskExecutor;
import com.sql.executor.export.service.ExportTaskService;
import com.sql.executor.export.service.SqlExportService;
import com.sql.executor.security.JwtTokenProvider;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/export")
public class SqlExportController {

    private static final Logger logger = LoggerFactory.getLogger(SqlExportController.class);

    @Autowired
    private SqlExportService sqlExportService;

    @Autowired
    private ExportTaskExecutor exportTaskExecutor;

    @Autowired
    private ExportTaskService exportTaskService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @PostMapping("/async/create")
    @RateLimiter(name = "sqlExecution", fallbackMethod = "rateLimitFallback")
    public ResponseEntity<ExportResponse> createExportTask(
            @Valid @RequestBody ExportRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {

        String createdBy = extractUsernameFromToken(authorizationHeader);
        logger.info("Export task creation request: createdBy={}", createdBy);

        try {
            String taskId = sqlExportService.createExportTask(
                    request.getSqlScript(), request.getFileName(), createdBy);

            exportTaskExecutor.executeTask(taskId);

            return ResponseEntity.ok(ExportResponse.success(taskId));

        } catch (Exception e) {
            logger.error("Export creation failed: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ExportResponse.failure("Export creation failed: " + e.getMessage()));
        }
    }

    @GetMapping("/task/{taskId}")
    public ResponseEntity<TaskStatusResponse> getTaskStatus(
            @PathVariable String taskId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {

        String createdBy = extractUsernameFromToken(authorizationHeader);

        try {
            ExportTask task = exportTaskService.getTaskByTaskId(taskId);

            if (!task.getCreatedBy().equals(createdBy)) {
                logger.warn("Access denied to task: taskId={}, requestedBy={}", taskId, createdBy);
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
            }

            return ResponseEntity.ok(TaskStatusResponse.fromEntity(task));

        } catch (Exception e) {
            logger.error("Failed to get task status: taskId={}", taskId, e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping("/tasks")
    public ResponseEntity<TaskListResponse> listTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {

        String createdBy = extractUsernameFromToken(authorizationHeader);

        List<ExportTask> tasks = exportTaskService.getTasksByUser(createdBy, page, size);
        int total = exportTaskService.getTaskCountByUser(createdBy);

        List<TaskStatusResponse> taskResponses = tasks.stream()
                .map(TaskStatusResponse::fromEntity)
                .collect(Collectors.toList());

        return ResponseEntity.ok(TaskListResponse.success(taskResponses, total, page, size));
    }

    @PostMapping("/download")
    public ResponseEntity<Resource> downloadFile(
            @Valid @RequestBody DownloadRequest request,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {

        String createdBy = extractUsernameFromToken(authorizationHeader);

        try {
            Resource resource = sqlExportService.downloadFile(request.getFileId(), createdBy);

            String fileName = "export.csv";
            String contentType = "application/octet-stream";
            String headerValue = "attachment; filename=\"" +
                    URLEncoder.encode(fileName, StandardCharsets.UTF_8.toString()) + "\"";

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(contentType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, headerValue)
                    .body(resource);

        } catch (Exception e) {
            logger.error("Failed to download file: fileId={}", request.getFileId(), e);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    private String extractUsernameFromToken(String authorizationHeader) {
        if (StringUtils.hasText(authorizationHeader) && authorizationHeader.startsWith("Bearer ")) {
            String token = authorizationHeader.substring(7);
            if (jwtTokenProvider.validateToken(token)) {
                return jwtTokenProvider.getUsernameFromToken(token);
            }
        }
        return "anonymous";
    }

    public ResponseEntity<ExportResponse> rateLimitFallback(ExportRequest request, Exception e) {
        logger.warn("Rate limit exceeded for export creation");
        return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                .body(ExportResponse.failure("Too many requests. Please try again later."));
    }
}
