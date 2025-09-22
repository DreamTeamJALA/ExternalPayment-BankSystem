package org.jala.university.application.dto;

import org.jala.university.domain.entity.UserRole;
import org.jala.university.domain.entity.UserStatus;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class UserDtoTest {
    @Test
    void buildUserDto_withValidData_shouldCreateAccountDtoSuccessfully() {

        UUID id = UUID.randomUUID();
        String name = "Test";
        String surname = "User";
        String email = "testmail@mail.com";
        String passwordHash = "abcDEF123";
        UserRole role = UserRole.EMPLOYEE;
        UserStatus status = UserStatus.ACTIVE;

        UserDto userDto = UserDto.builder()
                .id(id)
                .name(name)
                .surname(surname)
                .email(email)
                .passwordHash(passwordHash)
                .role(role)
                .status(status)
                .build();

        assertEquals(id, userDto.getId());
        assertEquals(name, userDto.getName());
        assertEquals(surname, userDto.getSurname());
        assertEquals(email, userDto.getEmail());
        assertEquals(passwordHash, userDto.getPasswordHash());
        assertEquals(role, userDto.getRole());
        assertEquals(status, userDto.getStatus());
    }
}
