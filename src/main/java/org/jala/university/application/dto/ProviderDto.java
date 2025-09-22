package org.jala.university.application.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.jala.university.domain.entity.ProviderStatus;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class ProviderDto {
    private Integer id;
    private String name;
    private String institutionName;
    private ProviderStatus status;
    private ServiceTypeDto serviceType;
    private LocalDateTime createdAt;
    private String legalDocumentation;
    private byte[] accountId;
    private String documentationNotes;
}
