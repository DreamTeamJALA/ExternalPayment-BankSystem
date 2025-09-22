package org.jala.university.application.dto;

import lombok.Builder;
import lombok.Data;
import org.jala.university.domain.entity.ServiceStatus;
import java.time.LocalDateTime;

@Data
@Builder
public final class ServiceDto {
    private Integer id;
    private String country;
    private String region;
    private ServiceStatus status;
    private LocalDateTime createdAt;
    private boolean verificationStatus;
    private Integer providerId;
    private Integer serviceTypeId;
    private String rates;
    private String providerName;
    private String serviceTypeName;

}
