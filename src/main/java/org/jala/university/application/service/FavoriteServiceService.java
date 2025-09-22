package org.jala.university.application.service;

import org.jala.university.application.dto.FavoriteServiceDto;
import org.jala.university.application.dto.UserDto;

import java.util.List;
import java.util.UUID;

public interface FavoriteServiceService {
    /**
     * Adds a service to user's favorites.
     *
     * @param userId the user's UUID
     * @param serviceId the service's ID
     * @return the created FavoriteServiceDto
     */
    FavoriteServiceDto addFavorite(UUID userId, Integer serviceId);

    /**
     * Removes a service from user's favorites.
     *
     * @param userId the user's UUID
     * @param serviceId the service's ID
     */
    void removeFavorite(UUID userId, Integer serviceId);

    /**
     * Gets all favorite services for a user.
     *
     * @param userDto the user DTO
     * @return list of favorite service DTOs
     */
    List<FavoriteServiceDto> getFavoriteServices(UserDto userDto);

    /**
     * Checks if a service is marked as favorite by a user.
     *
     * @param userId the user's UUID
     * @param serviceId the service's ID
     * @return true if the service is a favorite, false otherwise
     */
    boolean isFavorite(UUID userId, Integer serviceId);
}
