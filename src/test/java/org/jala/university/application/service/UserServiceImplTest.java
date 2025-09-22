package org.jala.university.application.service;

import org.jala.university.application.dto.UserDto;
import org.jala.university.application.mapper.UserMapper;
import org.jala.university.domain.entity.User;
import org.jala.university.domain.entity.UserRole;
import org.jala.university.domain.entity.UserStatus;
import org.jala.university.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class UserServiceImplTest {

    UserService userService;
    UserRepository userRepository;
    // Arrange
    List<User> users = List.of(
            User.builder()
                    .id(UUID.randomUUID())
                    .name("user1")
                    .surname("surname1")
                    .email("email1@email.com")
                    .role(UserRole.CLIENT)
                    .status(UserStatus.ACTIVE)
                    .build(),
            User.builder()
                    .id(UUID.randomUUID())
                    .name("user2")
                    .surname("surname2")
                    .email("email2@email.com")
                    .role(UserRole.CLIENT)
                    .status(UserStatus.BLOCKED)
                    .build(),
            User.builder()
                    .id(UUID.randomUUID())
                    .name("user3")
                    .surname("surname3")
                    .email("email3@email.com")
                    .role(UserRole.ADMIN)
                    .status(UserStatus.ACTIVE)
                    .build(),
            User.builder()
                    .id(UUID.randomUUID())
                    .name("user4")
                    .surname("surname4")
                    .email("email4@email.com")
                    .role(UserRole.ADMIN)
                    .status(UserStatus.BLOCKED)
                    .build()
    );

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        UserMapper userMapper = new UserMapper();
        userService = new UserServiceImpl(userRepository, userMapper);
    }

    @Test
    void createUser_shouldCreateUserSuccessfully() {
        // Arrange
        UUID savedId = UUID.randomUUID();

        UserDto userToCreate = UserDto.builder()
                .id((savedId))
                .name("TestUser")
                .surname("TestSurname")
                .email("test@email.com")
                .passwordHash("abcDEF123")
                .role(UserRole.CLIENT)
                .status(UserStatus.ACTIVE)
                .build();

        User savedUser = User.builder()
                .id(savedId)
                .name("TestUser")
                .surname("TestSurname")
                .email("test@email.com")
                .passwordHash("abcDEF123")
                .role(UserRole.CLIENT)
                .status(UserStatus.ACTIVE)
                .build();

        when(userRepository.persistUser(any(User.class))).thenReturn(savedUser);

        // Act
        UserDto result = userService.createUser(userToCreate);

        // Assert
        assertNotNull(result);
        assertEquals(savedId, result.getId());
        assertEquals("TestUser", result.getName());
        assertEquals("TestSurname", result.getSurname());
        assertEquals("test@email.com", result.getEmail());
        assertEquals("abcDEF123", result.getPasswordHash());
        assertEquals(UserRole.CLIENT, result.getRole());
        assertEquals(UserStatus.ACTIVE, result.getStatus());
    }


    @Test
    void getAllUsers_shouldReturnListOfUsers() {

        when(userRepository.getAllUsers()).thenReturn(users);

        // Act
        List<UserDto> result = userService.getAllUsers();

        // Assert
        assertEquals(4, result.size());
        assertEquals("user1", result.get(0).getName());
        assertEquals("user2", result.get(1).getName());
        assertEquals("user3", result.get(2).getName());
        assertEquals("user4", result.get(3).getName());
    }

    @Test
    void getFilterUsersRol_shouldReturnListOfUsers() {

        when(userRepository.getAllUsers()).thenReturn(users);

        // Act
        List<UserDto> result = userService.getFilterUsersRol(UserRole.CLIENT);

        // Assert
        assertEquals(2, result.size());
        assertEquals("user1", result.get(0).getName());
        assertEquals("user2", result.get(1).getName());
    }

    @Test
    void getFilterUsersStatus_shouldReturnListOfUsers() {

        when(userRepository.getAllUsers()).thenReturn(users);

        //Act
        List<UserDto> result = userService.getFilterUsersStatus(UserStatus.BLOCKED);

        //Assert
        assertEquals(2, result.size());
        assertEquals("user2", result.get(0).getName());
        assertEquals("user4", result.get(1).getName());
    }

    @Test
    void getFilterUsersStatus_WithActiveUsers_ShouldReturnOnlyActiveUsers() {

        User activeUser1 = User.builder()
                .id(UUID.randomUUID())
                .name("John")
                .surname("Doe")
                .email("john.doe@test.com")
                .passwordHash("hashedPassword")
                .role(UserRole.CLIENT)
                .status(UserStatus.ACTIVE)
                .created(new Date())
                .build();

        User activeUser2 = User.builder()
                .id(UUID.randomUUID())
                .name("Jane")
                .surname("Smith")
                .email("jane.smith@test.com")
                .passwordHash("hashedPassword")
                .role(UserRole.CLIENT)
                .status(UserStatus.ACTIVE)
                .created(new Date())
                .build();

        User inactiveUser = User.builder()
                .id(UUID.randomUUID())
                .name("Bob")
                .surname("Brown")
                .email("bob.brown@test.com")
                .passwordHash("hashedPassword")
                .role(UserRole.CLIENT)
                .status(UserStatus.INACTIVE)
                .created(new Date())
                .build();

        List<User> allUsers = Arrays.asList(activeUser1, activeUser2, inactiveUser);
        when(userRepository.getAllUsers()).thenReturn(allUsers);

        List<UserDto> result = userService.getFilterUsersStatus(UserStatus.ACTIVE);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(user -> user.getStatus() == UserStatus.ACTIVE));
        verify(userRepository, times(1)).getAllUsers();
    }

    @Test
    void getFilterUsersStatus_WithNoUsers_ShouldReturnEmptyList() {
        when(userRepository.getAllUsers()).thenReturn(Collections.emptyList());

        List<UserDto> result = userService.getFilterUsersStatus(UserStatus.ACTIVE);

        assertTrue(result.isEmpty());
        verify(userRepository, times(1)).getAllUsers();
    }

    @Test
    void getFilterUsersStatus_WithBlockedUsers_ShouldReturnOnlyBlockedUsers() {
        User blockedUser = User.builder()
                .id(UUID.randomUUID())
                .name("John")
                .surname("Blocked")
                .email("john.blocked@test.com")
                .passwordHash("hashedPassword")
                .role(UserRole.CLIENT)
                .status(UserStatus.BLOCKED)
                .created(new Date())
                .build();

        User activeUser = User.builder()
                .id(UUID.randomUUID())
                .name("Active")
                .surname("User")
                .email("active.user@test.com")
                .passwordHash("hashedPassword")
                .role(UserRole.CLIENT)
                .status(UserStatus.ACTIVE)
                .created(new Date())
                .build();

        List<User> allUsers = Arrays.asList(blockedUser, activeUser);
        when(userRepository.getAllUsers()).thenReturn(allUsers);

        List<UserDto> result = userService.getFilterUsersStatus(UserStatus.BLOCKED);

        assertEquals(1, result.size());
        assertEquals(UserStatus.BLOCKED, result.get(0).getStatus());
        verify(userRepository, times(1)).getAllUsers();
    }

    @Test
    void getFilterUsersStatus_WithNullStatus_ShouldReturnEmptyList() {
        User activeUser = User.builder()
                .id(UUID.randomUUID())
                .name("John")
                .surname("Doe")
                .email("john.doe@test.com")
                .passwordHash("hashedPassword")
                .role(UserRole.CLIENT)
                .status(UserStatus.ACTIVE)
                .created(new Date())
                .build();

        when(userRepository.getAllUsers()).thenReturn(Collections.singletonList(activeUser));

        List<UserDto> result = userService.getFilterUsersStatus(null);

        assertTrue(result.isEmpty());
        verify(userRepository, times(1)).getAllUsers();
    }

    @Test
    void getFilterUsersStatus_WithLargeDataset_ShouldFilterCorrectly() {
        List<User> users = IntStream.range(0, 100)
                .mapToObj(i -> User.builder()
                        .id(UUID.randomUUID())
                        .name("User" + i)
                        .surname("Surname" + i)
                        .email("user" + i + "@test.com")
                        .passwordHash("hashedPassword")
                        .role(UserRole.CLIENT)
                        .status(i % 2 == 0 ? UserStatus.ACTIVE : UserStatus.INACTIVE)
                        .created(new Date())
                        .build())
                .collect(Collectors.toList());

        when(userRepository.getAllUsers()).thenReturn(users);

        List<UserDto> result = userService.getFilterUsersStatus(UserStatus.ACTIVE);
        assertEquals(50, result.size());
        assertTrue(result.stream().allMatch(user -> user.getStatus() == UserStatus.ACTIVE));
        verify(userRepository, times(1)).getAllUsers();
    }

    @Test
    void getFilterUsersStatus_WithAllStatusTypes_ShouldFilterCorrectly() {
        List<User> users = Arrays.asList(
                User.builder()
                        .id(UUID.randomUUID())
                        .name("Active")
                        .surname("User")
                        .email("active@test.com")
                        .passwordHash("hashedPassword")
                        .role(UserRole.CLIENT)
                        .status(UserStatus.ACTIVE)
                        .created(new Date())
                        .build(),
                User.builder()
                        .id(UUID.randomUUID())
                        .name("Inactive")
                        .surname("User")
                        .email("inactive@test.com")
                        .passwordHash("hashedPassword")
                        .role(UserRole.CLIENT)
                        .status(UserStatus.INACTIVE)
                        .created(new Date())
                        .build(),
                User.builder()
                        .id(UUID.randomUUID())
                        .name("Blocked")
                        .surname("User")
                        .email("blocked@test.com")
                        .passwordHash("hashedPassword")
                        .role(UserRole.CLIENT)
                        .status(UserStatus.BLOCKED)
                        .created(new Date())
                        .build()
        );

        when(userRepository.getAllUsers()).thenReturn(users);
        for (UserStatus status : UserStatus.values()) {
            List<UserDto> result = userService.getFilterUsersStatus(status);

            assertEquals(1, result.size());
            assertEquals(status, result.get(0).getStatus());
        }

        verify(userRepository, times(UserStatus.values().length)).getAllUsers();
    }

    @Test
    void getFilterUsersStatus_WithMixedRolesAndStatuses_ShouldFilterByStatusOnly() {
        List<User> users = Arrays.asList(
                User.builder()
                        .id(UUID.randomUUID())
                        .name("Admin")
                        .surname("Active")
                        .email("admin.active@test.com")
                        .passwordHash("hashedPassword")
                        .role(UserRole.ADMIN)
                        .status(UserStatus.ACTIVE)
                        .created(new Date())
                        .build(),
                User.builder()
                        .id(UUID.randomUUID())
                        .name("Employee")
                        .surname("Active")
                        .email("employee.active@test.com")
                        .passwordHash("hashedPassword")
                        .role(UserRole.EMPLOYEE)
                        .status(UserStatus.ACTIVE)
                        .created(new Date())
                        .build(),
                User.builder()
                        .id(UUID.randomUUID())
                        .name("Client")
                        .surname("Inactive")
                        .email("client.inactive@test.com")
                        .passwordHash("hashedPassword")
                        .role(UserRole.CLIENT)
                        .status(UserStatus.INACTIVE)
                        .created(new Date())
                        .build()
        );

        when(userRepository.getAllUsers()).thenReturn(users);

        List<UserDto> result = userService.getFilterUsersStatus(UserStatus.ACTIVE);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(user -> user.getStatus() == UserStatus.ACTIVE));
        assertTrue(result.stream().anyMatch(user -> user.getRole() == UserRole.ADMIN));
        assertTrue(result.stream().anyMatch(user -> user.getRole() == UserRole.EMPLOYEE));
        verify(userRepository, times(1)).getAllUsers();
    }

    @Test
    void updateUser() {
        // Arrange
        UUID id = UUID.randomUUID();

        UserDto userDto = UserDto.builder()
                .id(id)
                .name("UpdatedUser")
                .surname("UpdatedSurname")
                .email("updated@email.com")
                .passwordHash("newPassword123")
                .role(UserRole.EMPLOYEE)
                .status(UserStatus.ACTIVE)
                .build();
        // Act
        userService.updateUser(userDto);
        // Assert
        verify(userRepository).persistUser(argThat(user ->
                user.getId().equals(userDto.getId()) &&
                        user.getName().equals(userDto.getName()) &&
                        user.getSurname().equals(userDto.getSurname()) &&
                        user.getEmail().equals(userDto.getEmail()) &&
                        user.getPasswordHash().equals(userDto.getPasswordHash()) &&
                        user.getRole() == userDto.getRole() &&
                        user.getStatus() == userDto.getStatus()
        ));
    }
}


