package org.jala.university.domain.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.jala.university.commons.domain.BaseEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;

@Entity
@Table(name = "debts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Debt implements BaseEntity<Integer> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    @Column(name = "contract_number")
    private String contractNumber;

    @Column(name = "nit")
    private String nit;

    @Column(name = "customer_code")
    private Integer customerCode;

    @Column(name = "amount")
    private BigDecimal amount;

    @Column(name = "description")
    private String description;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "service_type")
    private String serviceType;

    @Column(name = "status")
    private String status;

    /**
     * Gets the ID of the debt.
     * This method is safe to override as it simply returns the ID field.
     * @return the ID of the debt
     */
    @Override
    public Integer getId() {
        return id;
    }
}
