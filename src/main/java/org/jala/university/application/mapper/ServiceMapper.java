package org.jala.university.application.mapper;

import org.jala.university.application.dto.ServiceDto;
import org.jala.university.commons.application.mapper.Mapper;
import org.jala.university.domain.entity.ServiceEntity;
import org.springframework.stereotype.Component;

@Component
public final class ServiceMapper implements Mapper<ServiceEntity, ServiceDto> {
    @Override
    public ServiceEntity mapFrom(ServiceDto dto) {
        if (dto == null) {
            return null;
        }

        return ServiceEntity.builder()
                .id(dto.getId())
                .country(dto.getCountry())
                .region(dto.getRegion())
                .status(dto.getStatus())
                .createdAt(dto.getCreatedAt())
                .rates(dto.getRates())
                .verificationStatus(dto.isVerificationStatus())
                .build();
    }

    @Override
    public ServiceDto mapTo(ServiceEntity entity) {
        if (entity == null) {
            return null;
        }
        return ServiceDto.builder()
                .id(entity.getId())
                .country(entity.getCountry())
                .region(entity.getRegion())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .rates(entity.getRates())
                .verificationStatus(entity.isVerificationStatus())
                .providerId(entity.getProvider().getId())
                .serviceTypeId(entity.getServiceType().getId())
                .providerName(entity.getProvider().getName())
                .serviceTypeName(entity.getServiceType().getName())
                .build();
    }
}
