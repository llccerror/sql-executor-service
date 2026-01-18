package com.sql.executor.dto;

import java.util.ArrayList;
import java.util.List;

public class QueryResult {

    private List<String> columns;
    private List<List<Object>> rows;
    private int rowCount;

    public QueryResult() {
        this.columns = new ArrayList<>();
        this.rows = new ArrayList<>();
        this.rowCount = 0;
    }

    public QueryResult(List<String> columns) {
        this();
        this.columns = columns;
    }

    public List<String> getColumns() {
        return columns;
    }

    public void setColumns(List<String> columns) {
        this.columns = columns;
    }

    public List<List<Object>> getRows() {
        return rows;
    }

    public void setRows(List<List<Object>> rows) {
        this.rows = rows;
    }

    public int getRowCount() {
        return rowCount;
    }

    public void setRowCount(int rowCount) {
        this.rowCount = rowCount;
    }

    public void addRow(List<Object> row) {
        this.rows.add(row);
        this.rowCount++;
    }

    public boolean hasData() {
        return !rows.isEmpty();
    }
}