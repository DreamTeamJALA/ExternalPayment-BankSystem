package org.jala.university.application.service;

import org.jala.university.application.dto.ServiceDto;
import org.jala.university.application.mapper.ServiceMapper;
import org.jala.university.domain.entity.Provider;
import org.jala.university.domain.entity.ServiceEntity;
import org.jala.university.domain.entity.ServiceStatus;
import org.jala.university.domain.entity.ServiceType;
import org.jala.university.domain.repository.ProviderRepository;
import org.jala.university.domain.repository.ServiceRepository;
import org.jala.university.domain.repository.ServiceTypeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ServiceServiceImpl implements ServiceService {

    private final ServiceRepository repository;
    private final ServiceMapper mapper;
    private final ProviderRepository providerRepository;
    private final ServiceTypeRepository serviceTypeRepository;

    public ServiceServiceImpl(
            ServiceRepository repository,
            ServiceMapper mapper,
            ProviderRepository providerRepository,
            ServiceTypeRepository serviceTypeRepository
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.providerRepository = providerRepository;
        this.serviceTypeRepository = serviceTypeRepository;
    }

    /**
     * Creates a new service from the provided DTO.
     *
     * @param serviceDto
     * @return
     */
    @Override
    public ServiceDto createService(ServiceDto serviceDto) {
        validateServiceDto(serviceDto);
        ServiceEntity entity = mapper.mapFrom(serviceDto);

        Provider provider = providerRepository.findById(serviceDto.getProviderId());
        if (provider == null) {
            throw new IllegalArgumentException("Provider not found");
        }
        entity.setProvider(provider);

        ServiceType serviceType = serviceTypeRepository.findById(serviceDto.getServiceTypeId());
        if (serviceType == null) {
            throw new IllegalArgumentException("Service type not found");
        }
        entity.setServiceType(serviceType);

        ServiceEntity saved = repository.save(entity);
        return mapper.mapTo(saved);
    }

    private void validateServiceDto(ServiceDto serviceDto) {
        if (serviceDto.getRegion() == null) {
            throw new IllegalArgumentException("Region is required");
        }
    }

    /**
     * @return
     */
    @Override
    public List<ServiceDto> getAllServices() {
        return repository.findAllServices()
                .stream()
                .map(mapper::mapTo)
                .collect(Collectors.toList());
    }

    /**
     * Returns a list of services found from search criteria.
     * The search criteria are provider name, region and country.
     * @param criteria
     * @return List -ServiceDto-
     */
    @Override
    public List<ServiceDto> getAllServicesOnlyCriteria(String criteria) {
        return repository.findAllServicesOnlyCriteria(criteria)
                .stream()
                .map(mapper::mapTo)
                .collect(Collectors.toList());
    }

    /**

     * @param status
     * @return List -ServiceDto-
     */
    @Override
    public List<ServiceDto> getServicesByStatus(ServiceStatus status) {
        return repository.findAllServices()
                .stream()
                .filter(service -> service.getStatus() == status)
                .map(mapper::mapTo)
                .collect(Collectors.toList());
    }

    /**
     * @return
     */
    @Override
    public List<ServiceDto> getVerifiedServices() {
        return repository.findByVerificationStatusTrue()
                .stream()
                .map(mapper::mapTo)
                .collect(Collectors.toList());
    }

    /**
     * Returns a list of service found from the search criteria.
     * The search criteria are all every registered types
     * @param serviceType
     * @return List -ServiceDto-
     */
    @Override
    public List<ServiceDto> getFilterServiceTipe(String serviceType) {
        return repository.findByVerificationStatusTrue()
                .stream()
                .filter(service -> service.getServiceType().getName().equals(serviceType))
                .map(mapper::mapTo)
                .collect(Collectors.toList());
    }

    /**
     * @param serviceDto
     */
    @Override
    public void updateService(ServiceDto serviceDto) {
        validateServiceDto(serviceDto);

        ServiceEntity service = mapper.mapFrom(serviceDto);

        Provider provider = providerRepository.findById(serviceDto.getProviderId());
        if (provider == null) {
            throw new IllegalArgumentException("Provider not found");
        }
        service.setProvider(provider);

        ServiceType serviceType = serviceTypeRepository.findById(serviceDto.getServiceTypeId());
        if (serviceType == null) {
            throw new IllegalArgumentException("Service type not found");
        }
        service.setServiceType(serviceType);

        repository.saveService(service);
    }

    /**
     * Return a service list that is only for Users.
     * @return List < ServiceDto >
     */
    @Override
    public List<ServiceDto> onlyServiceToClient() {
        return repository.findByVerificationStatusTrue()
                .stream()
                .filter(service -> service.getStatus().equals(ServiceStatus.APPROVED))
                .map(mapper::mapTo)
                .collect(Collectors.toList());
    }

    /**
     * Return a service list that is only for Users.
     * Find the list by criteria.
     * @param criteria
     * @return List < ServiceDto >
     */
    @Override
    public List<ServiceDto> onlyServiceToClientByCriteria(String criteria) {
        return repository.findAllServicesOnlyCriteria(criteria)
                .stream()
                .filter(service -> (service.getStatus().equals(ServiceStatus.APPROVED)
                        && service.isVerificationStatus()))
                .map(mapper::mapTo)
                .collect(Collectors.toList());
    }


    /**
     * @param id
     */
    @Override
    public void deleteService(Integer id) {
        repository.deleteById(id);
    }
}
