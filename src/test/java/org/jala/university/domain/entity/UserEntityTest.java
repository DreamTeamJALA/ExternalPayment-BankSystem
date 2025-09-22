package org.jala.university.domain.entity;

import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class UserEntityTest {

    @Test
    void createUser_withValidData_shouldCreateUserEntitySuccessfully() {
        UUID id = UUID.randomUUID();
        String name = "Test";
        String surname = "User";
        String email = "testmail@mail.com";
        String passwordHash = "abcDEF123";
        UserRole role = UserRole.EMPLOYEE;
        UserStatus status = UserStatus.ACTIVE;
        Date createdAt = new Date();

        // Usamos el builder en lugar del constructor directo
        User user = User.builder()
                .id(id)
                .name(name)
                .surname(surname)
                .email(email)
                .passwordHash(passwordHash)
                .role(role)
                .status(status)
                .created(createdAt)
                .build();

        assertEquals(id, user.getId());
        assertEquals(name, user.getName());
        assertEquals(surname, user.getSurname());
        assertEquals(email, user.getEmail());
        assertEquals(passwordHash, user.getPasswordHash());
        assertEquals(role, user.getRole());
        assertEquals(status, user.getStatus());
        assertEquals(createdAt, user.getCreated());
    }

    @Test
    void userDefaultConstructor_shouldInitializeWithDefaultValues() {
        User user = new User();

        assertNull(user.getId());
        assertNull(user.getName());
        assertNull(user.getSurname());
        assertNull(user.getEmail());
        assertNull(user.getPasswordHash());
        assertNull(user.getRole());
        assertNull(user.getStatus());
        assertNull(user.getCreated());
    }
}