package com.library.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
@EnableAsync
public class AsyncConfig {

    /**
     * Configures the thread pool executor for async notification processing.
     * This allows wishlist notifications to be processed in the background
     * without blocking the main API response.
     */
    @Bean(name = "notificationExecutor")
    public Executor notificationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        // Core pool size - minimum number of threads to keep alive
        executor.setCorePoolSize(5);

        // Maximum pool size - maximum number of threads to create
        executor.setMaxPoolSize(20);

        // Queue capacity - number of tasks that can be queued when all threads are busy
        executor.setQueueCapacity(500);

        // Thread name prefix for logging/debugging
        executor.setThreadNamePrefix("notification-");

        // Rejection policy - what to do when queue is full
        executor.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());

        // Initialize the executor
        executor.initialize();

        return executor;
    }
}
