package org.jala.university.application.dto;

import lombok.Builder;
import lombok.Data;

import java.util.UUID;

@Data
@Builder
public class TransactionDto {
    private UUID accountId;
    private double amount;
    private String description;
    private long timestamp;
}
