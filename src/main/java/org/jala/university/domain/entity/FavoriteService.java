package org.jala.university.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jala.university.commons.domain.BaseEntity;

import java.time.LocalDateTime;

@Entity
@Table(name = "favorite_services")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FavoriteService implements BaseEntity<Integer> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceEntity service;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected final void onCreate() {
        createdAt = LocalDateTime.now();
    }

    @Override
    public final Integer getId() {
        return id;
    }
}
