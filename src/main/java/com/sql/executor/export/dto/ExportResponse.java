package com.sql.executor.export.dto;

public class ExportResponse {

    private boolean success;
    private String message;
    private String taskId;

    public ExportResponse() {
    }

    public static ExportResponse success(String taskId) {
        ExportResponse response = new ExportResponse();
        response.setSuccess(true);
        response.setMessage("Export task created successfully");
        response.setTaskId(taskId);
        return response;
    }

    public static ExportResponse failure(String message) {
        ExportResponse response = new ExportResponse();
        response.setSuccess(false);
        response.setMessage(message);
        return response;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }
}
