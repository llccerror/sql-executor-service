package com.sql.executor.config;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class SqlExecutorRateLimiterConfig {

    @Value("${resilience4j.ratelimiter.instances.sqlExecution.limit-for-period:10}")
    private int limitForPeriod;

    @Value("${resilience4j.ratelimiter.instances.sqlExecution.limit-refresh-period:1s}")
    private String limitRefreshPeriod;

    @Value("${resilience4j.ratelimiter.instances.sqlExecution.timeout-duration:5s}")
    private String timeoutDuration;

    @Bean
    public RateLimiterRegistry rateLimiterRegistry() {
        io.github.resilience4j.ratelimiter.RateLimiterConfig config = io.github.resilience4j.ratelimiter.RateLimiterConfig.custom()
                .limitForPeriod(limitForPeriod)
                .limitRefreshPeriod(Duration.parse("PT" + limitRefreshPeriod.toUpperCase()))
                .timeoutDuration(Duration.parse("PT" + timeoutDuration.toUpperCase()))
                .build();

        return RateLimiterRegistry.of(config);
    }

    @Bean
    public RateLimiter sqlExecutionRateLimiter(RateLimiterRegistry registry) {
        return registry.rateLimiter("sqlExecution");
    }
}