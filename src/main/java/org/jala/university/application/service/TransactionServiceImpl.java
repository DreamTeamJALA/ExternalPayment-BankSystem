package org.jala.university.application.service;

import org.jala.university.domain.repository.TransactionRepository;
import org.jala.university.application.dto.TransactionDto;
import org.jala.university.ServiceFactoryExternalPayment;

import java.util.UUID;

public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository txRepo = ServiceFactoryExternalPayment.transactionRepository();

    /**
     * Registers a debit or credit transaction.
     *
     * @param accountId ID of the account
     * @param amount positive (credit) or negative (debit) amount
     * @param description description of the transaction
     */
    @Override
    public void record(UUID accountId, double amount, String description) {
        TransactionDto tx = TransactionDto.builder()
                .accountId(accountId)
                .amount(amount)
                .description(description)
                .timestamp(System.currentTimeMillis())
                .build();

        txRepo.save(tx);
    }
}
