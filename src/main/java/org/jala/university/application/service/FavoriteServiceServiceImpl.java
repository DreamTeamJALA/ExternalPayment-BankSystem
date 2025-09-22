package org.jala.university.application.service;

import jakarta.persistence.EntityManager;
import org.jala.university.ServiceFactoryExternalPayment;
import org.jala.university.application.dto.FavoriteServiceDto;
import org.jala.university.application.dto.UserDto;
import org.jala.university.application.mapper.ServiceMapper;
import org.jala.university.application.mapper.UserMapper;
import org.jala.university.domain.entity.FavoriteService;
import org.jala.university.domain.entity.ServiceEntity;
import org.jala.university.domain.entity.User;
import org.jala.university.domain.repository.FavoriteServiceRepository;
import org.jala.university.infrastructure.persistance.FavoriteServiceRepositoryImpl;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class FavoriteServiceServiceImpl implements FavoriteServiceService {

    private final FavoriteServiceRepository repository;
    private final UserMapper userMapper;
    private final ServiceMapper serviceMapper;
    private final EntityManager entityManager;

    public FavoriteServiceServiceImpl() {
        this.entityManager = ServiceFactoryExternalPayment.getAccountEntityManager();
        this.repository = new FavoriteServiceRepositoryImpl(entityManager);
        this.userMapper = new UserMapper();
        this.serviceMapper = new ServiceMapper();
    }

    @Override
    public final FavoriteServiceDto addFavorite(UUID userId, Integer serviceId) {
        User user = entityManager.getReference(User.class, userId);
        ServiceEntity service = entityManager.getReference(ServiceEntity.class, serviceId);

        FavoriteService favorite = FavoriteService.builder()
                .user(user)
                .service(service)
                .build();

        entityManager.getTransaction().begin();
        entityManager.persist(favorite);
        entityManager.getTransaction().commit();

        return mapToDto(favorite);
    }

    @Override
    public final void removeFavorite(UUID userId, Integer serviceId) {
        repository.removeFavorite(userId, serviceId);
    }

    @Override
    public final List<FavoriteServiceDto> getFavoriteServices(UserDto userDto) {
        User user = userMapper.mapFrom(userDto);
        return repository.findByUser(user)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public final boolean isFavorite(UUID userId, Integer serviceId) {
        return repository.isFavorite(userId, serviceId);
    }

    private FavoriteServiceDto mapToDto(FavoriteService entity) {
        return FavoriteServiceDto.builder()
                .id(entity.getId())
                .user(userMapper.mapTo(entity.getUser()))
                .service(serviceMapper.mapTo(entity.getService()))
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
