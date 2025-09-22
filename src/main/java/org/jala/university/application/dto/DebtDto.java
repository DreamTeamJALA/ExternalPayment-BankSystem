package org.jala.university.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Data Transfer Object for Debt entity.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DebtDto {
    private Integer id;

    /**
     * The contract number.
     */
    private String contractNumber;

    /**
     * The NIT (tax identification number).
     */
    private String nit;

    /**
     * The customer code.
     */
    private Integer customerCode;

    /**
     * The debt amount.
     */
    private BigDecimal amount;

    /**
     * The debt description.
     */
    private String description;

    /**
     * The due date.
     */
    private LocalDate dueDate;

    /**
     * The service type.
     */
    private String serviceType;

    /**
     * The debt status.
     */
    private String status;
}
