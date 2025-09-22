package org.jala.university.domain.repository;

import org.jala.university.commons.domain.Repository;
import org.jala.university.domain.entity.User;

import java.util.List;
import java.util.UUID;

/**
 * Repository interface for managing User persistence operations.
 */
public interface UserRepository extends Repository<User, UUID> {

    /**
     * Finds a User by their email address.
     *
     * @param email the email to search for
     * @return the User with the specified email, or null if not found
     */
    User findByEmail(String email);

    /**
     * Returns all users.
     *
     * @return list of all users
     */
    List<User> getAllUsers();

    /**
     * Saves or updates a User entity.
     *
     * @param user the User to save
     * @return the persisted User
     */
    User persistUser(User user);

    /**
     * Finds users by matching name, surname, or email against the criteria.
     *
     * @param criteria search string to match name, surname, or email
     * @return list of matching users
     */
    List<User> findByNameSurnameEmail(String criteria);

    /**
     * Counts all users.
     *
     * @return total number of users
     */
    long count();

    /**
     * Retrieves a user by ID (replacement for final findById).
     *
     * @param id the user's UUID
     * @return the found User or null
     */
    User getById(UUID id);

    /**
     * Deletes a user by ID (replacement for final deleteById).
     *
     * @param id the user's UUID
     */
    void removeById(UUID id);
}
