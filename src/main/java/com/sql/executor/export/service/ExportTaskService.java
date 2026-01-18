package com.sql.executor.export.service;

import com.sql.executor.export.config.ExportProperties;
import com.sql.executor.export.entity.ExportTask;
import com.sql.executor.export.enums.TaskStatus;
import com.sql.executor.export.exception.ExportException;
import com.sql.executor.export.repository.ExportTaskRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

@Service
public class ExportTaskService {

    private static final Logger logger = LoggerFactory.getLogger(ExportTaskService.class);

    @Autowired
    private ExportTaskRepository exportTaskRepository;

    @Autowired
    private ExportProperties exportProperties;

    @Autowired
    private MockFileStorageService fileStorageService;

    @Transactional
    public ExportTask createTask(String sqlScript, String createdBy) {
        ExportTask task = new ExportTask(UUID.randomUUID().toString(), sqlScript, createdBy);
        ExportTask saved = exportTaskRepository.save(task);
        logger.info("Export task created: taskId={}, createdBy={}", saved.getTaskId(), createdBy);
        return saved;
    }

    public ExportTask getTaskByTaskId(String taskId) {
        return exportTaskRepository.findByTaskId(taskId)
                .orElseThrow(() -> new ExportException("Task not found: " + taskId));
    }

    public List<ExportTask> getTasksByUser(String createdBy, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdTime").descending());
        return exportTaskRepository.findByCreatedByOrderByCreatedTimeDesc(createdBy, pageable);
    }

    public int getTaskCountByUser(String createdBy) {
        return Math.toIntExact(exportTaskRepository.countByCreatedBy(createdBy));
    }

    public int getActiveTaskCountByUser(String createdBy) {
        return Math.toIntExact(exportTaskRepository.countByCreatedByAndStatus(
                createdBy, TaskStatus.RUNNING));
    }

    public int getTaskCountLastHour(String createdBy) {
        Timestamp oneHourAgo = new Timestamp(System.currentTimeMillis() - 3600000);
        return Math.toIntExact(exportTaskRepository.countByCreatedByAndCreatedTimeAfter(
                createdBy, oneHourAgo));
    }

    @Transactional
    public void updateTaskStatus(String taskId, TaskStatus status) {
        ExportTask task = getTaskByTaskId(taskId);
        task.setStatus(status);

        if (status == TaskStatus.RUNNING) {
            task.setStartTime(new Timestamp(System.currentTimeMillis()));
        } else if (status == TaskStatus.SUCCESS || status == TaskStatus.FAILED) {
            task.setEndTime(new Timestamp(System.currentTimeMillis()));
        }

        exportTaskRepository.save(task);
        logger.info("Task status updated: taskId={}, status={}", taskId, status);
    }

    @Transactional
    public void updateTaskWithResult(String taskId, String fileId, String fileName, int rowCount) {
        ExportTask task = getTaskByTaskId(taskId);
        task.setFileId(fileId);
        task.setFileName(fileName);
        task.setRowCount(rowCount);

        try {
            long fileSize = fileStorageService.getFileSize(fileId);
            task.setFileSize(fileSize);
        } catch (Exception e) {
            logger.warn("Failed to get file size for fileId={}", fileId, e);
        }

        exportTaskRepository.save(task);
        logger.info("Task result updated: taskId={}, fileId={}, rows={}", taskId, fileId, rowCount);
    }

    @Transactional
    public void updateTaskWithError(String taskId, String errorMessage) {
        ExportTask task = getTaskByTaskId(taskId);
        task.setErrorMessage(errorMessage);
        exportTaskRepository.save(task);
        logger.error("Task error updated: taskId={}, error={}", taskId, errorMessage);
    }

    @Scheduled(cron = "${export.task.cleanup-cron:0 0 2 * * ?}")
    @Transactional
    public void cleanupOldTasks() {
        if (!exportProperties.getTask().isAutoCleanupEnabled()) {
            return;
        }

        Timestamp cutoffDate = new Timestamp(
                System.currentTimeMillis() - exportProperties.getTask().getRetentionDays() * 86400000L);

        List<ExportTask> allTasks = exportTaskRepository.findAll();
        int deletedCount = 0;
        int fileDeletedCount = 0;

        for (ExportTask task : allTasks) {
            if (task.getCreatedTime().before(cutoffDate)) {
                if (task.getFileId() != null) {
                    try {
                        fileStorageService.deleteFile(task.getFileId());
                        fileDeletedCount++;
                    } catch (Exception e) {
                        logger.warn("Failed to delete file for task: taskId={}, fileId={}",
                                task.getTaskId(), task.getFileId());
                    }
                }
                exportTaskRepository.delete(task);
                deletedCount++;
            }
        }

        logger.info("Cleaned up {} old export tasks and {} files", deletedCount, fileDeletedCount);
    }
}
