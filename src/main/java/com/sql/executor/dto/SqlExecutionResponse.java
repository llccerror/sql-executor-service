package com.sql.executor.dto;

import java.util.List;
import java.util.Map;

public class SqlExecutionResponse {

    private boolean success;
    private String message;
    private QueryResult queryResult;
    private int affectedRows;
    private long executionTime;

    public SqlExecutionResponse() {
    }

    public SqlExecutionResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public static SqlExecutionResponse success(String message) {
        return new SqlExecutionResponse(true, message);
    }

    public static SqlExecutionResponse success(String message, QueryResult queryResult) {
        SqlExecutionResponse response = new SqlExecutionResponse(true, message);
        response.setQueryResult(queryResult);
        return response;
    }

    public static SqlExecutionResponse success(String message, int affectedRows) {
        SqlExecutionResponse response = new SqlExecutionResponse(true, message);
        response.setAffectedRows(affectedRows);
        return response;
    }

    public static SqlExecutionResponse failure(String message) {
        return new SqlExecutionResponse(false, message);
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

    public QueryResult getQueryResult() {
        return queryResult;
    }

    public void setQueryResult(QueryResult queryResult) {
        this.queryResult = queryResult;
    }

    public int getAffectedRows() {
        return affectedRows;
    }

    public void setAffectedRows(int affectedRows) {
        this.affectedRows = affectedRows;
    }

    public long getExecutionTime() {
        return executionTime;
    }

    public void setExecutionTime(long executionTime) {
        this.executionTime = executionTime;
    }
}