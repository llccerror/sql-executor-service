package com.sql.executor.export.service;

import com.sql.executor.export.config.ExportProperties;
import com.sql.executor.export.entity.ExportTask;
import com.sql.executor.export.enums.TaskStatus;
import com.sql.executor.export.exception.ExportException;
import com.sql.executor.export.exception.FileStorageException;
import com.sql.executor.parser.JSQLParserHelper;
import com.sql.executor.service.SqlParserService;
import com.sql.executor.service.SqlSecurityValidator;
import com.sql.executor.util.EnvironmentUtil;
import net.sf.jsqlparser.statement.Statement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SqlExportService {

    private static final Logger logger = LoggerFactory.getLogger(SqlExportService.class);

    @Autowired
    private SqlSecurityValidator securityValidator;

    @Autowired
    private CsvExportService csvExportService;

    @Autowired
    private ExportTaskService exportTaskService;

    @Autowired
    private SqlParserService parserService;

    @Autowired
    private ExportProperties exportProperties;

    @Transactional
    public String createExportTask(String sqlScript, String fileName, String createdBy) {
        logger.info("Creating export task: createdBy={}", createdBy);

        securityValidator.validate(sqlScript);

        validateSelectOnly(sqlScript);
        validateUserLimits(createdBy);

        ExportTask task = exportTaskService.createTask(sqlScript, createdBy);

        return task.getTaskId();
    }

    private void validateSelectOnly(String sqlScript) {
        List<Statement> statements = parserService.parseStatements(sqlScript);

        for (Statement stmt : statements) {
            String type = JSQLParserHelper.getStatementType(stmt);
            if (!type.equalsIgnoreCase("SELECT")) {
                throw new ExportException(
                        "Export only supports SELECT statements, found: " + type,
                        "EXPORT_NOT_SELECT"
                );
            }
        }
    }

    private void validateUserLimits(String createdBy) {
        int activeCount = exportTaskService.getActiveTaskCountByUser(createdBy);
        if (activeCount >= exportProperties.getSecurity().getMaxConcurrentExports()) {
            throw new ExportException(
                    "Too many concurrent exports (maximum: " +
                            exportProperties.getSecurity().getMaxConcurrentExports() + ")",
                    "EXPORT_TOO_MANY_CONCURRENT"
            );
        }

        int hourlyCount = exportTaskService.getTaskCountLastHour(createdBy);
        if (hourlyCount >= exportProperties.getSecurity().getMaxExportsPerHour()) {
            throw new ExportException(
                    "Too many exports per hour (maximum: " +
                            exportProperties.getSecurity().getMaxExportsPerHour() + ")",
                    "EXPORT_TOO_MANY_HOURLY"
            );
        }
    }

    @Async("exportTaskExecutor")
    public void executeExport(String taskId) {
        logger.info("Executing export task: taskId={}", taskId);

        ExportTask task = exportTaskService.getTaskByTaskId(taskId);

        try {
            exportTaskService.updateTaskStatus(taskId, TaskStatus.RUNNING);

            String fileId = csvExportService.exportToCsv(task.getSqlScript(), task.getFileName());

            exportTaskService.updateTaskWithResult(taskId, fileId,
                    task.getFileName() != null ? task.getFileName() : "export.csv", 0);

            exportTaskService.updateTaskStatus(taskId, TaskStatus.SUCCESS);

            logger.info("Export task completed successfully: taskId={}, fileId={}", taskId, fileId);

        } catch (ExportException e) {
            logger.error("Export task failed: taskId={}, error={}", taskId, e.getMessage());
            String errorMessage = EnvironmentUtil.isDevelopmentEnvironment() ?
                    e.getMessage() : "Export failed due to internal error";
            exportTaskService.updateTaskWithError(taskId, errorMessage);
            exportTaskService.updateTaskStatus(taskId, TaskStatus.FAILED);

        } catch (FileStorageException e) {
            logger.error("File storage error in export task: taskId={}", taskId, e);
            String errorMessage = EnvironmentUtil.isDevelopmentEnvironment() ?
                    e.getMessage() : "File storage error occurred";
            exportTaskService.updateTaskWithError(taskId, errorMessage);
            exportTaskService.updateTaskStatus(taskId, TaskStatus.FAILED);

        } catch (Exception e) {
            logger.error("Export task unexpected error: taskId={}", taskId, e);
            String errorMessage = EnvironmentUtil.isDevelopmentEnvironment() ?
                    e.getMessage() : "Unexpected error occurred during export";
            exportTaskService.updateTaskWithError(taskId, errorMessage);
            exportTaskService.updateTaskStatus(taskId, TaskStatus.FAILED);
        }
    }

    public Resource downloadFile(String fileId, String createdBy) {
        ExportTask task = exportTaskService.getTaskByTaskId(fileId);

        if (!task.getCreatedBy().equals(createdBy)) {
            throw new ExportException("Access denied to file: " + fileId, "EXPORT_ACCESS_DENIED");
        }

        if (task.getStatus() != TaskStatus.SUCCESS) {
            throw new ExportException("Export task is not completed: " + task.getTaskId(), "EXPORT_NOT_COMPLETED");
        }

        if (task.getFileId() == null) {
            throw new ExportException("File not found for task: " + task.getTaskId(), "EXPORT_FILE_NOT_FOUND");
        }

        return csvExportService.downloadFile(task.getFileId());
    }
}
