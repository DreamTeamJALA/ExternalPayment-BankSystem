package org.jala.university.application.service;

import java.util.UUID;

/**
 * Handles transaction recording in persistent storage.
 */
public interface TransactionService {

    /**
     * Records a debit or credit transaction for a specific account.
     *
     * @param accountId
     * @param amount
     * @param description
     */
    void record(UUID accountId, double amount, String description);
}
