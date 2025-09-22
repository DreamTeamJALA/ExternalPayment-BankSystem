package org.jala.university.application.service;

import org.jala.university.application.dto.PaymentHistoryDto;

import java.util.List;
import java.util.UUID;

public interface PaymentHistoryService {
    PaymentHistoryDto save(PaymentHistoryDto dto);

    List<PaymentHistoryDto> getByUserId(UUID userId);

    List<PaymentHistoryDto> getAll();

    List<PaymentHistoryDto> getByAccountId(UUID accountId);

    PaymentHistoryDto getById(UUID id);
}
