package org.jala.university.domain.repository;

import org.jala.university.domain.entity.PaymentHistory;

import java.util.List;
import java.util.UUID;

public interface PaymentHistoryRepository {
    PaymentHistory save(PaymentHistory paymentHistory);

    List<PaymentHistory> findByUserId(UUID userId);

    List<PaymentHistory> findByAccountId(UUID accountId);

    List<PaymentHistory> findAll();

    PaymentHistory findById(UUID id);
}
