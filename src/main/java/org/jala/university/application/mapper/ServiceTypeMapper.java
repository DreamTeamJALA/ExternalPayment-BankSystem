package org.jala.university.application.mapper;

import lombok.Data;
import org.jala.university.application.dto.ServiceTypeDto;
import org.jala.university.commons.application.mapper.Mapper;
import org.jala.university.domain.entity.ServiceType;
import org.springframework.stereotype.Component;

@Component
@Data
public class ServiceTypeMapper implements Mapper<ServiceType, ServiceTypeDto> {

    @Override
    public final ServiceTypeDto mapTo(ServiceType serviceType) {
        return ServiceTypeDto.builder()
                .id(serviceType.getId())
                .name(serviceType.getName())
                .build();
    }

    @Override
    public final ServiceType mapFrom(ServiceTypeDto dto) {
        ServiceType serviceType = new ServiceType();
        serviceType.setId(dto.getId());
        serviceType.setName(dto.getName());
        return serviceType;
    }
}
