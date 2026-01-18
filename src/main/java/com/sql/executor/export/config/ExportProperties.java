package com.sql.executor.export.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.Min;

@Component
@ConfigurationProperties(prefix = "export")
@Validated
public class ExportProperties {

    private Async async = new Async();
    private Csv csv = new Csv();
    private Task task = new Task();
    private Security security = new Security();

    public static class Async {
        @Min(1)
        private int corePoolSize = 5;
        @Min(1)
        private int maxPoolSize = 10;
        @Min(1)
        private int queueCapacity = 100;
        private String threadNamePrefix = "export-";

        public int getCorePoolSize() {
            return corePoolSize;
        }

        public void setCorePoolSize(int corePoolSize) {
            this.corePoolSize = corePoolSize;
        }

        public int getMaxPoolSize() {
            return maxPoolSize;
        }

        public void setMaxPoolSize(int maxPoolSize) {
            this.maxPoolSize = maxPoolSize;
        }

        public int getQueueCapacity() {
            return queueCapacity;
        }

        public void setQueueCapacity(int queueCapacity) {
            this.queueCapacity = queueCapacity;
        }

        public String getThreadNamePrefix() {
            return threadNamePrefix;
        }

        public void setThreadNamePrefix(String threadNamePrefix) {
            this.threadNamePrefix = threadNamePrefix;
        }
    }

    public static class Csv {
        @Min(1)
        private int batchSize = 10000;
        @Min(1)
        private int bufferSize = 8192;
        @Min(1)
        private int maxRows = 5000000;
        private String fileNamePrefix = "export_";
        private String tempDir = System.getProperty("java.io.tmpdir");
        private String charset = "UTF-8";

        public int getBatchSize() {
            return batchSize;
        }

        public void setBatchSize(int batchSize) {
            this.batchSize = batchSize;
        }

        public int getBufferSize() {
            return bufferSize;
        }

        public void setBufferSize(int bufferSize) {
            this.bufferSize = bufferSize;
        }

        public int getMaxRows() {
            return maxRows;
        }

        public void setMaxRows(int maxRows) {
            this.maxRows = maxRows;
        }

        public String getFileNamePrefix() {
            return fileNamePrefix;
        }

        public void setFileNamePrefix(String fileNamePrefix) {
            this.fileNamePrefix = fileNamePrefix;
        }

        public String getTempDir() {
            return tempDir;
        }

        public void setTempDir(String tempDir) {
            this.tempDir = tempDir;
        }

        public String getCharset() {
            return charset;
        }

        public void setCharset(String charset) {
            this.charset = charset;
        }
    }

    public static class Task {
        @Min(1)
        private int retentionDays = 7;
        private boolean autoCleanupEnabled = true;
        private String cleanupCron = "0 0 2 * * ?";

        public int getRetentionDays() {
            return retentionDays;
        }

        public void setRetentionDays(int retentionDays) {
            this.retentionDays = retentionDays;
        }

        public boolean isAutoCleanupEnabled() {
            return autoCleanupEnabled;
        }

        public void setAutoCleanupEnabled(boolean autoCleanupEnabled) {
            this.autoCleanupEnabled = autoCleanupEnabled;
        }

        public String getCleanupCron() {
            return cleanupCron;
        }

        public void setCleanupCron(String cleanupCron) {
            this.cleanupCron = cleanupCron;
        }
    }

    public static class Security {
        @Min(1)
        private int maxConcurrentExports = 5;
        @Min(1)
        private int maxExportsPerHour = 10;

        public int getMaxConcurrentExports() {
            return maxConcurrentExports;
        }

        public void setMaxConcurrentExports(int maxConcurrentExports) {
            this.maxConcurrentExports = maxConcurrentExports;
        }

        public int getMaxExportsPerHour() {
            return maxExportsPerHour;
        }

        public void setMaxExportsPerHour(int maxExportsPerHour) {
            this.maxExportsPerHour = maxExportsPerHour;
        }
    }

    public Async getAsync() {
        return async;
    }

    public void setAsync(Async async) {
        this.async = async;
    }

    public Csv getCsv() {
        return csv;
    }

    public void setCsv(Csv csv) {
        this.csv = csv;
    }

    public Task getTask() {
        return task;
    }

    public void setTask(Task task) {
        this.task = task;
    }

    public Security getSecurity() {
        return security;
    }

    public void setSecurity(Security security) {
        this.security = security;
    }
}
