package org.jala.university.domain.entity;

import jakarta.persistence.*;
import org.jala.university.commons.domain.BaseEntity;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Represents a payment history record in the system.
 */
@Entity
@Table(name = "payment_history")
public final class PaymentHistory implements BaseEntity<UUID> {
    private static final int CURRENCY_LENGTH = 3;
    private static final int STATUS_LENGTH = 10;

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "payment_reference", nullable = false, unique = true)
    private String paymentReference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private org.jala.university.domain.entity.User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private org.jala.university.domain.entity.Account account;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private org.jala.university.domain.entity.ServiceEntity service;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_id", nullable = false)
    private org.jala.university.domain.entity.Provider provider;

    @Column(name = "payment_date", nullable = false)
    private LocalDateTime paymentDate;

    @Column(nullable = false, length = CURRENCY_LENGTH)
    private String currency;

    @Column(nullable = false)
    private Double amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = STATUS_LENGTH)
    private PaymentStatus status;

    @Column(name = "payment_details", columnDefinition = "JSON", nullable = false)
    private String paymentDetails;

    public PaymentHistory() {
    }

    // Getters and setters with Javadoc
    @Override
    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getPaymentReference() {
        return paymentReference;
    }

    public void setPaymentReference(String paymentReference) {
        this.paymentReference = paymentReference;
    }

    public org.jala.university.domain.entity.User getUser() {
        return user;
    }

    public void setUser(org.jala.university.domain.entity.User user) {
        this.user = user;
    }

    public org.jala.university.domain.entity.Account getAccount() {
        return account;
    }

    public void setAccount(org.jala.university.domain.entity.Account account) {
        this.account = account;
    }

    public org.jala.university.domain.entity.ServiceEntity getService() {
        return service;
    }

    public void setService(org.jala.university.domain.entity.ServiceEntity service) {
        this.service = service;
    }

    public org.jala.university.domain.entity.Provider getProvider() {
        return provider;
    }

    public void setProvider(org.jala.university.domain.entity.Provider provider) {
        this.provider = provider;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public String getPaymentDetails() {
        return paymentDetails;
    }

    public void setPaymentDetails(String paymentDetails) {
        this.paymentDetails = paymentDetails;
    }
}
