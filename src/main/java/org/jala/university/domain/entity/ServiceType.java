package org.jala.university.domain.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.jala.university.commons.domain.BaseEntity;

@Entity
@Table(name = "service_types")
@Getter
@Setter
public class ServiceType implements BaseEntity<Integer> {

    private static final int MAX_LENGTH = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(length = MAX_LENGTH, nullable = false)
    private String name;

    /**
     * Gets the unique identifier of the ServiceType entity.
     * This method implements the BaseEntity<Integer> interface.
     * @return the unique identifier of the entity
     */
    @Override
    public Integer getId() {
        return id;
    }
}
