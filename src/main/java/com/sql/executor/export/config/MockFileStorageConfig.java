package com.sql.executor.export.config;

import com.sql.executor.export.service.MockFileStorageService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MockFileStorageConfig {

    @Value("${mock-storage.base-path:#{null}}")
    private String basePath;

    @Value("${mock-storage.enabled:true}")
    private boolean enabled;

    @Bean
    @ConditionalOnProperty(name = "mock-storage.enabled", havingValue = "true")
    public MockFileStorageService mockFileStorageService() {
        if (basePath == null) {
            basePath = System.getProperty("java.io.tmpdir") + "/sql-exports";
        }
        return new MockFileStorageService(basePath);
    }
}
