package com.sql.executor.export.service;

import com.sql.executor.export.config.ExportProperties;
import com.sql.executor.export.exception.ExportException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

@Service
public class CsvExportService {

    private static final Logger logger = LoggerFactory.getLogger(CsvExportService.class);

    @Autowired
    private DataSource dataSource;

    @Autowired
    private ExportProperties exportProperties;

    @Autowired
    private MockFileStorageService fileStorageService;

    public String exportToCsv(String sqlScript, String fileName) throws Exception {
        logger.info("Starting CSV export for SQL: {}", sqlScript);
        long startTime = System.currentTimeMillis();

        String fileId = null;
        Path tempFile = null;
        int rowCount = 0;

        try {
            Path tempDir = Paths.get(exportProperties.getCsv().getTempDir());
            Files.createDirectories(tempDir);
            tempFile = Files.createTempFile(tempDir, "export-", ".csv");

            JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
            jdbcTemplate.setQueryTimeout(exportProperties.getCsv().getBatchSize() / 1000);

            final String[] headers = new String[1];
            final int[] rowCountRef = {0};
            final StringBuilder csvContent = new StringBuilder();

            jdbcTemplate.query(sqlScript, new RowCallbackHandler() {
                @Override
                public void processRow(ResultSet rs) throws SQLException {
                    try {
                        if (headers[0] == null) {
                            ResultSetMetaData metaData = rs.getMetaData();
                            int columnCount = metaData.getColumnCount();
                            String[] columnNames = new String[columnCount];
                            for (int i = 1; i <= columnCount; i++) {
                                columnNames[i - 1] = metaData.getColumnName(i);
                            }
                            headers[0] = String.join(",", columnNames);
                            csvContent.append(headers[0]).append("\n");
                        }

                        ResultSetMetaData metaData = rs.getMetaData();
                        int columnCount = metaData.getColumnCount();
                        String[] row = new String[columnCount];
                        for (int i = 1; i <= columnCount; i++) {
                            Object value = rs.getObject(i);
                            row[i - 1] = value != null ? escapeCsv(value.toString()) : "";
                        }
                        csvContent.append(String.join(",", row)).append("\n");
                        rowCountRef[0]++;

                        if (rowCountRef[0] % exportProperties.getCsv().getBatchSize() == 0) {
                            logger.debug("Exported {} rows", rowCountRef[0]);
                        }

                        if (rowCountRef[0] >= exportProperties.getCsv().getMaxRows()) {
                            logger.warn("Reached maximum rows limit: {}", exportProperties.getCsv().getMaxRows());
                        }
                    } catch (RuntimeException e) {
                        throw e;
                    } catch (Exception e) {
                        throw new SQLException("Failed to process row", e);
                    }
                }
            });

            rowCount = rowCountRef[0];

            if (rowCount == 0) {
                throw new ExportException("Query returned no rows to export");
            }

            try {
                Files.write(tempFile, csvContent.toString().getBytes(exportProperties.getCsv().getCharset()));
            } catch (IOException e) {
                throw new ExportException("Failed to write temp file", e);
            }

            String finalFileName = fileName != null ? fileName :
                    exportProperties.getCsv().getFileNamePrefix() + System.currentTimeMillis() + ".csv";

            byte[] fileContent;
            try {
                fileContent = Files.readAllBytes(tempFile);
            } catch (IOException e) {
                throw new ExportException("Failed to read temp file", e);
            }
            fileId = fileStorageService.storeBytes(fileContent, finalFileName);

            long duration = System.currentTimeMillis() - startTime;
            logger.info("CSV export completed: fileId={}, rows={}, duration={}ms", fileId, rowCount, duration);

            return fileId;

        } catch (ExportException e) {
            throw e;
        } catch (Exception e) {
            logger.error("CSV export failed: {}", e.getMessage(), e);
            throw new ExportException("CSV export failed: " + e.getMessage(), e);
        } finally {
            if (tempFile != null && Files.exists(tempFile)) {
                try {
                    Files.delete(tempFile);
                } catch (IOException e) {
                    logger.warn("Failed to delete temp file: {}", tempFile, e);
                }
            }
        }
    }

    private String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    public Resource downloadFile(String fileId) {
        return fileStorageService.loadFileAsResource(fileId);
    }
}
