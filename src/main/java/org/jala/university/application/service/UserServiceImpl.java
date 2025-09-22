package org.jala.university.application.service;

import org.jala.university.application.dto.UserDto;
import org.jala.university.application.mapper.UserMapper;
import org.jala.university.domain.entity.User;
import org.jala.university.domain.entity.UserRole;
import org.jala.university.domain.entity.UserStatus;
import org.jala.university.domain.repository.UserRepository;
import org.mindrot.jbcrypt.BCrypt;

import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Implementation of the UserService interface.
 */
public final class UserServiceImpl implements UserService {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository,
                           UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper   = userMapper;
    }

    @Override
    public UserDto createUser(UserDto userDto) {
        validateEmail(userDto.getEmail());

        if (userDto.getPasswordHash() == null
                || userDto.getPasswordHash().isEmpty()) {
            throw new IllegalArgumentException("Password must not be empty");
        }

        // Hash password
        String hash = BCrypt.hashpw(userDto.getPasswordHash(),
                BCrypt.gensalt());
        userDto.setPasswordHash(hash);

        // Defaults
        if (userDto.getStatus() == null) {
            userDto.setStatus(UserStatus.ACTIVE);
        }
        if (userDto.getCreatedAt() == null) {
            userDto.setCreatedAt(new Date());
        }

        // Persist
        User toSave    = userMapper.mapFrom(userDto);
        User persisted = userRepository.persistUser(toSave);
        return userMapper.mapTo(persisted);
    }

    @Override
    public UserDto findById(UUID id) {
        User entity = userRepository.getById(id);
        return entity == null
                ? null
                : userMapper.mapTo(entity);
    }

    @Override
    public UserDto findByEmail(String email) {
        User entity = userRepository.findByEmail(email);
        return entity == null
                ? null
                : userMapper.mapTo(entity);
    }

    @Override
    public List<UserDto> findByNameSurnameEmail(String criteria) {
        return userRepository.findByNameSurnameEmail(criteria).stream()
                .map(userMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDto> getAllUsers() {
        return userRepository.getAllUsers().stream()
                .map(userMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDto> getFilterUsersRol(UserRole role) {
        return userRepository.getAllUsers().stream()
                .filter(u -> u.getRole() == role)
                .map(userMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserDto> getFilterUsersStatus(UserStatus status) {
        return userRepository.getAllUsers().stream()
                .filter(u -> u.getStatus() == status)
                .map(userMapper::mapTo)
                .collect(Collectors.toList());
    }

    @Override
    public boolean verifyPassword(String plain, String hashed) {
        return BCrypt.checkpw(plain, hashed);
    }

    @Override
    public void updateUser(UserDto userDto) {
        User toUpdate = userMapper.mapFrom(userDto);
        userRepository.persistUser(toUpdate);
    }

    @Override
    public void deleteUser(UUID id) {
        userRepository.removeById(id);
    }

    @Override
    public int getTotalUsers() {
        return (int) userRepository.count();
    }

    private void validateEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }

    @Override
    public List<UserDto> getRecentUsers(int limit) {
        return userRepository.getAllUsers().stream()
                .sorted((u1, u2) -> u2.getCreated().compareTo(u1.getCreated()))
                .limit(limit)
                .map(userMapper::mapTo)
                .collect(Collectors.toList());
    }
}
