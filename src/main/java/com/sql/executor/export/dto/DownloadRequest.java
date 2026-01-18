package com.sql.executor.export.dto;

import javax.validation.constraints.NotBlank;

public class DownloadRequest {

    @NotBlank(message = "File ID cannot be blank")
    private String fileId;

    public DownloadRequest() {
    }

    public DownloadRequest(String fileId) {
        this.fileId = fileId;
    }

    public String getFileId() {
        return fileId;
    }

    public void setFileId(String fileId) {
        this.fileId = fileId;
    }
}
