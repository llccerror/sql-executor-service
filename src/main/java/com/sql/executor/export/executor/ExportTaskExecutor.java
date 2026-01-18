package com.sql.executor.export.executor;

import com.sql.executor.export.service.ExportTaskService;
import com.sql.executor.export.service.SqlExportService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executor;

@Component
public class ExportTaskExecutor {

    private static final Logger logger = LoggerFactory.getLogger(ExportTaskExecutor.class);

    @Autowired
    private SqlExportService sqlExportService;

    @Autowired
    private ExportTaskService exportTaskService;

    @Autowired
    private Executor exportTaskExecutorBean;

    @Async("exportTaskExecutor")
    public void executeTask(String taskId) {
        logger.info("Starting export task execution: taskId={}", taskId);

        try {
            sqlExportService.executeExport(taskId);
        } catch (Exception e) {
            logger.error("Export task executor failed: taskId={}", taskId, e);
            exportTaskService.updateTaskWithError(taskId, "Executor error: " + e.getMessage());
        }
    }
}
