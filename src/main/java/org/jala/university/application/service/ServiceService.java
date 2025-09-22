package org.jala.university.application.service;

import org.jala.university.application.dto.ServiceDto;
import org.jala.university.domain.entity.ServiceStatus;
import java.util.List;

public interface ServiceService {
    ServiceDto createService(ServiceDto serviceDto);
    List<ServiceDto> getAllServices();
    List<ServiceDto> getAllServicesOnlyCriteria(String criteria);
    void updateService(ServiceDto serviceDto);
    List<ServiceDto> onlyServiceToClient();
    List<ServiceDto> onlyServiceToClientByCriteria(String criteria);
    void deleteService(Integer id);
    List<ServiceDto> getServicesByStatus(ServiceStatus status);
    List<ServiceDto> getVerifiedServices();
    List<ServiceDto> getFilterServiceTipe(String serviceType);
}
