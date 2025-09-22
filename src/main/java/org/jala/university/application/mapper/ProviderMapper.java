package org.jala.university.application.mapper;

import org.jala.university.application.dto.ProviderDto;
import org.jala.university.commons.application.mapper.Mapper;
import org.jala.university.domain.entity.Provider;
import org.springframework.stereotype.Component;

@Component
public class ProviderMapper implements Mapper<Provider, ProviderDto> {

    private final ServiceTypeMapper serviceTypeMapper;

    public ProviderMapper(ServiceTypeMapper serviceTypeMapper) {
        this.serviceTypeMapper = serviceTypeMapper;
    }

    @Override
    public final ProviderDto mapTo(Provider provider) {
        if (provider == null) {
            return null;
        }
        ProviderDto dto = new ProviderDto();
        dto.setId(provider.getId());
        dto.setName(provider.getName());
        dto.setInstitutionName(provider.getInstitutionName());
        dto.setStatus(provider.getStatus());
        dto.setCreatedAt(provider.getCreatedAt());
        if (provider.getServiceType() != null) {
            dto.setServiceType(serviceTypeMapper.mapTo(provider.getServiceType()));
        }
        dto.setLegalDocumentation(provider.getLegalDocumentation());
        dto.setAccountId(provider.getAccountId());
        return dto;
    }

    @Override
    public final Provider mapFrom(ProviderDto dto) {
        if (dto == null) {
            return null;
        }
        Provider provider = new Provider();
        provider.setName(dto.getName());
        provider.setInstitutionName(dto.getInstitutionName());
        provider.setStatus(dto.getStatus());
        provider.setCreatedAt(dto.getCreatedAt());
        if (dto.getServiceType() != null) {
            provider.setServiceType(serviceTypeMapper.mapFrom(dto.getServiceType()));
        }
        provider.setLegalDocumentation(dto.getLegalDocumentation());
        return provider;
    }
}
