package org.jala.university.application.mapper;

import org.jala.university.application.dto.PaymentHistoryDto;
import org.jala.university.domain.entity.PaymentHistory;
import org.jala.university.domain.entity.PaymentStatus;

public final class PaymentHistoryMapper {
    public PaymentHistoryDto toDto(PaymentHistory entity) {
        if (entity == null) {
            return null;
        }
        return PaymentHistoryDto.builder()
                .id(entity.getId())
                .paymentReference(entity.getPaymentReference())
                .userId(entity.getUser().getId())
                .accountId(entity.getAccount().getId())
                .serviceId(entity.getService().getId())
                .providerId(entity.getProvider().getId())
                .paymentDate(entity.getPaymentDate())
                .currency(entity.getCurrency())
                .amount(entity.getAmount())
                .status(entity.getStatus().name())
                .paymentDetails(entity.getPaymentDetails())
                .build();
    }

    public PaymentHistory toEntity(PaymentHistoryDto dto) {
        if (dto == null) {
            return null;
        }
        PaymentHistory entity = new PaymentHistory();
        entity.setId(dto.getId());
        entity.setPaymentReference(dto.getPaymentReference());
        if (dto.getUserId() != null) {
            org.jala.university.domain.entity.User userRef = new org.jala.university.domain.entity.User();
            userRef.setId(dto.getUserId());
            entity.setUser(userRef);
        }
        if (dto.getAccountId() != null) {
            org.jala.university.domain.entity.Account accRef = new org.jala.university.domain.entity.Account();
            accRef.setId(dto.getAccountId());
            entity.setAccount(accRef);
        }
        if (dto.getServiceId() != null) {
            org.jala.university.domain.entity.ServiceEntity svcRef
                    = new org.jala.university.domain.entity.ServiceEntity();
            svcRef.setId(dto.getServiceId());
            entity.setService(svcRef);
        }
        if (dto.getProviderId() != null) {
            org.jala.university.domain.entity.Provider provRef = new org.jala.university.domain.entity.Provider();
            provRef.setId(dto.getProviderId());
            entity.setProvider(provRef);
        }
        entity.setPaymentDate(dto.getPaymentDate());
        entity.setCurrency(dto.getCurrency());
        entity.setAmount(dto.getAmount());
        if (dto.getStatus() != null) {
            entity.setStatus(PaymentStatus.valueOf(dto.getStatus()));
        }
        entity.setPaymentDetails(dto.getPaymentDetails());
        return entity;
    }
}
