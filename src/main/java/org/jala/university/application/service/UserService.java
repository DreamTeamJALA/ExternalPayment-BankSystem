package org.jala.university.application.service;

import org.jala.university.application.dto.UserDto;
import org.jala.university.domain.entity.UserRole;
import org.jala.university.domain.entity.UserStatus;

import java.util.List;
import java.util.UUID;

public interface UserService {

    // Create a new user
    UserDto createUser(UserDto user);

    // Retrieve user by unique ID
    UserDto findById(UUID id);

    // Retrieve user by email address
    UserDto findByEmail(String email);

    // Search users by name, surname or email matching criteria
    List<UserDto> findByNameSurnameEmail(String criteria);

    // Retrieve all users
    List<UserDto> getAllUsers();

    // Filter users by role
    List<UserDto> getFilterUsersRol(UserRole role);

    // Filter users by status
    List<UserDto> getFilterUsersStatus(UserStatus status);

    // Verify if plain password matches hashed password
    boolean verifyPassword(String plainPassword, String hashedPassword);

    // Update an existing user
    void updateUser(UserDto userDto);

    // Delete user by unique ID
    void deleteUser(UUID id);

    // Get the total number of users
    int getTotalUsers();

    List<UserDto> getRecentUsers(int limit);
}
