package org.jala.university.domain.repository;

import org.jala.university.commons.domain.Repository;
import org.jala.university.domain.entity.ServiceEntity;

import java.util.List;

public interface ServiceRepository extends Repository<ServiceEntity, Integer> {
    List<ServiceEntity> findAllServices();
    List<ServiceEntity> findAllServicesOnlyCriteria(String criteria);
    ServiceEntity saveService(ServiceEntity service);
    List<ServiceEntity> findByVerificationStatusTrue();
    void deleteById(Integer id);
    boolean existsActiveServicesByProviderId(Integer providerId);
}
