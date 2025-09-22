package org.jala.university.application.dto;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public final class PaymentHistoryDto {
    private UUID id;
    private String paymentReference;
    private UUID userId;
    private UUID accountId;
    private Integer serviceId;
    private Integer providerId;
    private LocalDateTime paymentDate;
    private String currency;
    private Double amount;
    private String status;
    private String paymentDetails;
}
