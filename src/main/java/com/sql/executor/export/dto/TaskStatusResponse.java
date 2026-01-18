package com.sql.executor.export.dto;

import com.sql.executor.export.entity.ExportTask;
import com.sql.executor.export.enums.TaskStatus;

public class TaskStatusResponse {

    private String taskId;
    private TaskStatus status;
    private String fileName;
    private Long fileSize;
    private Integer rowCount;
    private String errorMessage;
    private Long startTime;
    private Long endTime;
    private Long createdTime;

    public TaskStatusResponse() {
    }

    public static TaskStatusResponse fromEntity(ExportTask task) {
        TaskStatusResponse response = new TaskStatusResponse();
        response.setTaskId(task.getTaskId());
        response.setStatus(task.getStatus());
        response.setFileName(task.getFileName());
        response.setFileSize(task.getFileSize());
        response.setRowCount(task.getRowCount());
        response.setErrorMessage(task.getErrorMessage());
        response.setStartTime(task.getStartTime() != null ? task.getStartTime().getTime() : null);
        response.setEndTime(task.getEndTime() != null ? task.getEndTime().getTime() : null);
        response.setCreatedTime(task.getCreatedTime().getTime());
        return response;
    }

    // Getters and Setters
    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public Integer getRowCount() {
        return rowCount;
    }

    public void setRowCount(Integer rowCount) {
        this.rowCount = rowCount;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public Long getStartTime() {
        return startTime;
    }

    public void setStartTime(Long startTime) {
        this.startTime = startTime;
    }

    public Long getEndTime() {
        return endTime;
    }

    public void setEndTime(Long endTime) {
        this.endTime = endTime;
    }

    public Long getCreatedTime() {
        return createdTime;
    }

    public void setCreatedTime(Long createdTime) {
        this.createdTime = createdTime;
    }
}
