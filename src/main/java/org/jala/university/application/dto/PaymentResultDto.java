package org.jala.university.application.dto;

public record PaymentResultDto(
        boolean success,
        String message,
        double newPayerBalance,
        double newPayeeBalance
) {
}
