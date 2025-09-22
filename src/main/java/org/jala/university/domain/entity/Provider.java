package org.jala.university.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jala.university.commons.domain.BaseEntity;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "providers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Provider implements BaseEntity<Integer> {

    private static final int MAX_LENGTH = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = MAX_LENGTH, nullable = false)
    private String name;

    @Column(name = "institution_name", length = MAX_LENGTH)
    private String institutionName;

    @Column(name = "account_id")
    private byte[] accountId;

    @Column(name = "legal_documentation", columnDefinition = "TEXT")
    private String legalDocumentation;

    @Enumerated(EnumType.STRING)
    private ProviderStatus status;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "service_type_id", nullable = false)
    private ServiceType serviceType;

    @OneToMany(mappedBy = "provider", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ServiceEntity> services;

    /**
     * Callback del ciclo de vida de JPA que se ejecuta antes de persistir la entidad.
     * Este método establece la fecha de creación automáticamente.
     * Ejemplo de extensión segura:
     * {@code
     *
     * @Override
     * @PrePersist protected void onCreate() {
     * super.onCreate();
     * // Lógica adicional aquí
     * }
     * }
     */
    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Obtiene el identificador único de la entidad Provider.
     * Este método implementa la interfaz BaseEntity<Integer>.
     *
     * @return el identificador único de la entidad
     */
    @Override
    public Integer getId() {
        return id;
    }

    @Column(name = "rejection_reason")
    private String rejectionReason;

    /**
     * Obtiene el motivo de rechazo del proveedor.
     *
     * @return texto explicando la causa del rechazo, o null si no aplica
     */
    public String getRejectionReason() {
        return rejectionReason;
    }


    /**
     * Establece el motivo de rechazo del proveedor.
     *
     * @param rejectionReason motivo textual de la validación fallida
     */
    public void setRejectionReason(String rejectionReason) {
        this.rejectionReason = rejectionReason;
    }

}
