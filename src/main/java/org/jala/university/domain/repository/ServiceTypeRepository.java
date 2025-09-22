package org.jala.university.domain.repository;

import org.jala.university.commons.domain.Repository;
import org.jala.university.domain.entity.ServiceType;

import java.util.List;
import java.util.Optional;

public interface ServiceTypeRepository extends Repository<ServiceType, Integer> {
    Optional<ServiceType> findByName(String name);

    List<ServiceType> getServices();
}
