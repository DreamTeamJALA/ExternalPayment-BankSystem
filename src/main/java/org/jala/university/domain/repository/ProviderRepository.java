package org.jala.university.domain.repository;

import org.jala.university.commons.domain.Repository;
import org.jala.university.domain.entity.Provider;
import org.jala.university.domain.entity.ProviderStatus;

import java.util.List;
import java.util.Optional;

public interface ProviderRepository extends Repository<Provider, Integer> {
    List<Provider> findByStatus(ProviderStatus status);

    Optional<Provider> findByName(String name);

    List<Provider> findAllProvidersOnlyCriteria(String criteria);
}
