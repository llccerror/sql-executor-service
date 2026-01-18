package com.sql.executor.export.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class ExportRequest {

    @NotBlank(message = "SQL script cannot be blank")
    @Size(max = 10000, message = "SQL script length cannot exceed 10000 characters")
    private String sqlScript;

    private String fileName;

    public ExportRequest() {
    }

    public ExportRequest(String sqlScript) {
        this.sqlScript = sqlScript;
    }

    public String getSqlScript() {
        return sqlScript;
    }

    public void setSqlScript(String sqlScript) {
        this.sqlScript = sqlScript;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
}
