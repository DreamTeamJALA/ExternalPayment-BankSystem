package org.jala.university.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.jala.university.commons.domain.BaseEntity;

import java.time.LocalDateTime;

import static org.jala.university.domain.entity.ServiceStatus.*;

@Entity
@Table(name = "services")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public final class ServiceEntity implements BaseEntity<Integer> {

    private static final int FIFTY_MAX_LENGTH = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "region", nullable = false, length = FIFTY_MAX_LENGTH)
    private String region;

    @Column(name = "verificationStatus", nullable = false)
    private boolean verificationStatus;

    @Column(name = "country", nullable = false, length = FIFTY_MAX_LENGTH)
    private String country;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ServiceStatus status;

    @Column(name = "createdAt", updatable = false)
    private LocalDateTime createdAt;

    @Column(columnDefinition = "JSON")
    private String rates;

    @ManyToOne
    @JoinColumn(name = "provider_id", nullable = false)
    private Provider provider;

    @ManyToOne
    @JoinColumn(name = "service_type_id", nullable = false)
    private ServiceType serviceType;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @Override
    public Integer getId() {
        return id;
    }
}
