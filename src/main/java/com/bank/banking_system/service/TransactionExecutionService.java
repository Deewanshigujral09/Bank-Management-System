package com.bank.banking_system.service;

import org.springframework.stereotype.Service;

import java.util.concurrent.*;

@Service
public class TransactionExecutionService {

    private final ExecutorService executor;

    public TransactionExecutionService(
            ExecutorService transactionExecutor) {

        this.executor = transactionExecutor;
    }

    public <T> T execute(Callable<T> task) {

        try {
            Future<T> future = executor.submit(task);
            return future.get();

        } catch (InterruptedException ex) {

            Thread.currentThread().interrupt();

            throw new RuntimeException(
                "Transaction processing interrupted", ex
            );

        } catch (ExecutionException ex) {

            Throwable cause = ex.getCause();

            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }

            throw new RuntimeException(
                "Transaction processing failed", cause
            );

        } catch (RejectedExecutionException ex) {

            throw new RuntimeException(
                "Transaction queue is full. Retry later.", ex
            );
        }
    }
}