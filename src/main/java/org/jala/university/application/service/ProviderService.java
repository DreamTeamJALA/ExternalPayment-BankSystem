package org.jala.university.application.service;

import org.jala.university.application.dto.ProviderDto;
import org.jala.university.domain.entity.ProviderStatus;

import java.util.List;

public interface ProviderService {
    ProviderDto saveProvider(ProviderDto provider);

    List<ProviderDto> getProviders();

    void updateProvider(ProviderDto provider);

    void deleteProvider(Integer id);

    List<ProviderDto> getProvidersByStatus(ProviderStatus status);

    List<ProviderDto> getAllProvidersOnlyCriteria(String criteria);
}
