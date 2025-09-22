package org.jala.university.infrastructure.persistance;

import org.jala.university.application.dto.TransactionDto;
import org.jala.university.domain.repository.TransactionRepository;

/**
 * Implementation of the TransactionRepository interface for transaction persistence
 * operations.
 */
public class TransactionRepositoryImpl implements TransactionRepository {

    /**
     * Saves a transaction to the repository.
     * @param transaction the transaction data transfer object to be saved.
     */
    @Override
    public void save(TransactionDto transaction) {
        System.out.println("Transaction saved: " + transaction.getDescription());
    }
}
