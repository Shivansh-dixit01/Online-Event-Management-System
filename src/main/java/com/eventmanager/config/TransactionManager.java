package com.eventmanager.config;

/**
 * Executes multi-step database mutations inside a single atomic transaction.
 */
public interface TransactionManager {
    <T> T executeInTransaction(TransactionCallback<T> callback);
}
