package org.jala.university.application.mapper;

import org.jala.university.application.dto.FavoriteServiceDto;
import org.jala.university.application.dto.ServiceDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.commons.application.mapper.Mapper;
import org.jala.university.domain.entity.FavoriteService;
import org.jala.university.domain.entity.User;
import org.jala.university.domain.entity.ServiceEntity;

public final class FavoriteServiceMapper implements Mapper<FavoriteService, FavoriteServiceDto> {

    private final UserMapper userMapper = new UserMapper();
    private final ServiceMapper serviceMapper = new ServiceMapper();

    @Override
    public FavoriteServiceDto mapTo(FavoriteService entity) {
        if (entity == null) {
            return null;
        }
        UserDto userDto = userMapper.mapTo(entity.getUser());
        ServiceDto serviceDto = serviceMapper.mapTo(entity.getService());

        FavoriteServiceDto.FavoriteServiceDtoBuilder builder = FavoriteServiceDto.builder()
                .id(entity.getId())
                .user(userDto)
                .service(serviceDto)
                .createdAt(entity.getCreatedAt());

        return builder.build();
    }

    @Override
    public FavoriteService mapFrom(FavoriteServiceDto dto) {
        if (dto == null) {
            return null;
        }

        FavoriteService.FavoriteServiceBuilder builder = FavoriteService.builder()
                .id(dto.getId())
                .createdAt(dto.getCreatedAt());

        if (dto.getUser().getId() != null) {
            User user = User.builder().id(dto.getUser().getId()).build();
            builder.user(user);
        }

        if (dto.getService().getId() != null) {
            ServiceEntity service = ServiceEntity.builder().id(dto.getService().getId()).build();
            builder.service(service);
        }

        return builder.build();
    }
}
