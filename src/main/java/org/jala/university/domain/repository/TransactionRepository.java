package org.jala.university.domain.repository;

import org.jala.university.application.dto.TransactionDto;

public interface TransactionRepository {
    void save(TransactionDto transaction);
}
