package org.jala.university.application.dto;

import lombok.Builder;
import lombok.Data;
import org.jala.university.domain.entity.UserRole;
import org.jala.university.domain.entity.UserStatus;

import java.util.Date;
import java.util.UUID;

/**
 * Data Transfer Object for User details.
 */
@Builder
@Data
public class UserDto {

    private UUID id;
    private String name;
    private String surname;
    private String email;
    private String passwordHash;
    private UserRole role;
    private UserStatus status;
    private Date createdAt;
}
