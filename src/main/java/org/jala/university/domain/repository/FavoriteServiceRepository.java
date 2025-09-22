package org.jala.university.domain.repository;

import org.jala.university.commons.domain.Repository;
import org.jala.university.domain.entity.FavoriteService;
import org.jala.university.domain.entity.User;

import java.util.List;
import java.util.UUID;

public interface FavoriteServiceRepository extends Repository<FavoriteService, Integer> {

    /**
     * Finds all favorite services for a given user.
     *
     * @param user the User entity
     * @return list of FavoriteService entities for the user
     */
    List<FavoriteService> findByUser(User user);

    /**
     * Checks if a service is marked as favorite by a user.
     *
     * @param userId    the user's UUID
     * @param serviceId the service's ID
     * @return true if the service is a favorite, false otherwise
     */
    boolean isFavorite(UUID userId, Integer serviceId);

    /**
     * Removes a favorite service.
     *
     * @param userId    the user's UUID
     * @param serviceId the service's ID
     */
    void removeFavorite(UUID userId, Integer serviceId);
}
