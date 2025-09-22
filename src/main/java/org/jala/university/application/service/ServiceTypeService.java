package org.jala.university.application.service;

import org.jala.university.application.dto.ProviderDto;
import org.jala.university.application.dto.ServiceTypeDto;

import java.util.List;

public interface ServiceTypeService {
    List<ServiceTypeDto> getServiceTypes();

    List<String> getServiceTypeNames();

    ServiceTypeDto saveTypeService(ProviderDto provider);

    ServiceTypeDto getTypeServiceByName(String name);

    void save(ServiceTypeDto dto);
}
