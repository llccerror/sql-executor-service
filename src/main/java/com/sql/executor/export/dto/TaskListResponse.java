package com.sql.executor.export.dto;

import java.util.List;

public class TaskListResponse {

    private boolean success;
    private String message;
    private List<TaskStatusResponse> tasks;
    private int total;
    private int page;
    private int size;

    public TaskListResponse() {
    }

    public static TaskListResponse success(List<TaskStatusResponse> tasks, int total, int page, int size) {
        TaskListResponse response = new TaskListResponse();
        response.setSuccess(true);
        response.setMessage("Tasks retrieved successfully");
        response.setTasks(tasks);
        response.setTotal(total);
        response.setPage(page);
        response.setSize(size);
        return response;
    }

    // Getters and Setters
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

    public List<TaskStatusResponse> getTasks() {
        return tasks;
    }

    public void setTasks(List<TaskStatusResponse> tasks) {
        this.tasks = tasks;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public int getPage() {
        return page;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }
}
