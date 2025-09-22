package org.jala.university.application.service;

import org.jala.university.application.dto.ProviderDto;
import org.jala.university.application.dto.ServiceTypeDto;
import org.jala.university.application.mapper.ServiceTypeMapper;
import org.jala.university.domain.entity.ServiceType;
import org.jala.university.domain.repository.ServiceTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for managing service types.
 */
@Service
@Transactional
public final class ServiceTypeImpl implements ServiceTypeService {

    private final ServiceTypeRepository serviceTypeRepository;
    private final ServiceTypeMapper serviceTypeMapper;

    public ServiceTypeImpl(ServiceTypeRepository serviceTypeRepository, ServiceTypeMapper serviceTypeMapper) {
        this.serviceTypeRepository = serviceTypeRepository;
        this.serviceTypeMapper = serviceTypeMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ServiceTypeDto> getServiceTypes() {
        return serviceTypeRepository.getServices()
                .stream()
                .map(serviceTypeMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getServiceTypeNames() {
        return serviceTypeRepository.getServices()
                .stream()
                .map(ServiceType::getName)
                .collect(Collectors.toList());
    }

    @Override
    public ServiceTypeDto saveTypeService(ProviderDto provider) {
        ServiceType serviceType = new ServiceType();
        serviceType.setName(provider.getName());
        ServiceType saved = serviceTypeRepository.save(serviceType);
        return serviceTypeMapper.mapTo(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ServiceTypeDto getTypeServiceByName(String name) {
        return serviceTypeRepository.findByName(name)
                .map(serviceTypeMapper::mapTo)
                .orElse(null);
    }

    /**
     * Persists a new service type in the database.
     *
     * @param dto DTO containing the new ServiceType data.
     */
    @Override
    public void save(final ServiceTypeDto dto) {
        ServiceType entity = serviceTypeMapper.mapFrom(dto);
        serviceTypeRepository.save(entity);
    }
}
