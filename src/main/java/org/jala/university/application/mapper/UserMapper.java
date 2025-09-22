package org.jala.university.application.mapper;

import org.jala.university.application.dto.UserDto;
import org.jala.university.commons.application.mapper.Mapper;
import org.jala.university.domain.entity.User;

public final class UserMapper implements Mapper<User, UserDto> {

    @Override
    public UserDto mapTo(User user) {
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .surname(user.getSurname())
                .email(user.getEmail())
                .passwordHash(user.getPasswordHash())
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreated())
                .build();
    }

    @Override
    public User mapFrom(UserDto userDto) {
        return User.builder()
                .id(userDto.getId())
                .name(userDto.getName())
                .surname(userDto.getSurname())
                .email(userDto.getEmail())
                .passwordHash(userDto.getPasswordHash())
                .role(userDto.getRole())
                .status(userDto.getStatus())
                .created(userDto.getCreatedAt())
                .build();
    }
}
