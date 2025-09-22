package org.jala.university.application.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FavoriteServiceDto {
    private Integer id;
    private ServiceDto service;
    private UserDto user;
    private LocalDateTime createdAt;
}
