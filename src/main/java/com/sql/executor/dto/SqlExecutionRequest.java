package com.sql.executor.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

public class SqlExecutionRequest {

    @NotBlank(message = "SQL script cannot be blank")
    @Size(max = 10000, message = "SQL script length cannot exceed 10000 characters")
    private String sqlScript;

    public SqlExecutionRequest() {
    }

    public SqlExecutionRequest(String sqlScript) {
        this.sqlScript = sqlScript;
    }

    public String getSqlScript() {
        return sqlScript;
    }

    public void setSqlScript(String sqlScript) {
        this.sqlScript = sqlScript;
    }
}