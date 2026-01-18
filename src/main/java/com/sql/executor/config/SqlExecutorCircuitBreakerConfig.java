package com.sql.executor.config;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class SqlExecutorCircuitBreakerConfig {

    @Value("${resilience4j.circuitbreaker.instances.sqlExecution.failure-rate-threshold:50}")
    private int failureRateThreshold;

    @Value("${resilience4j.circuitbreaker.instances.sqlExecution.wait-duration-in-open-state:10s}")
    private String waitDuration;

    @Value("${resilience4j.circuitbreaker.instances.sqlExecution.sliding-window-size:10}")
    private int slidingWindowSize;

    @Value("${resilience4j.circuitbreaker.instances.sqlExecution.minimum-number-of-calls:5}")
    private int minimumNumberOfCalls;

    @Bean
    public CircuitBreakerRegistry circuitBreakerRegistry() {
        CircuitBreakerConfig config = CircuitBreakerConfig.custom()
                .failureRateThreshold(failureRateThreshold)
                .waitDurationInOpenState(Duration.parse("PT" + waitDuration.toUpperCase()))
                .slidingWindowSize(slidingWindowSize)
                .minimumNumberOfCalls(minimumNumberOfCalls)
                .build();

        return CircuitBreakerRegistry.of(config);
    }

    @Bean
    public CircuitBreaker sqlExecutionCircuitBreaker(CircuitBreakerRegistry registry) {
        return registry.circuitBreaker("sqlExecution");
    }
}
