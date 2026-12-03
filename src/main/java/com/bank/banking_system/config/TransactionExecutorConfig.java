package com.bank.banking_system.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.*;

@Configuration
public class TransactionExecutorConfig {

    @Bean(destroyMethod = "shutdown")
    public ExecutorService transactionExecutor() {

        return new ThreadPoolExecutor(
            10,
            20,
            60,
            TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(500),
            new ThreadPoolExecutor.AbortPolicy()
        );
    }
}